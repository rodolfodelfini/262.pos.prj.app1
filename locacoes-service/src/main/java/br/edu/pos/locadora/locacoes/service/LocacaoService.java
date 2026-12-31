package br.edu.pos.locadora.locacoes.service;

import br.edu.pos.locadora.locacoes.client.FrotaClient;
import br.edu.pos.locadora.locacoes.dto.ReservaRequest;
import br.edu.pos.locadora.locacoes.dto.VeiculoFrota;
import br.edu.pos.locadora.locacoes.exception.ConflitoException;
import br.edu.pos.locadora.locacoes.exception.RecursoNaoEncontradoException;
import br.edu.pos.locadora.locacoes.exception.RegraNegocioException;
import br.edu.pos.locadora.locacoes.model.Cliente;
import br.edu.pos.locadora.locacoes.model.Locacao;
import br.edu.pos.locadora.locacoes.model.StatusLocacao;
import br.edu.pos.locadora.locacoes.repository.LocacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LocacaoService {
    private final LocacaoRepository locacoes;
    private final ClienteService clientes;
    private final FrotaClient frota;

    public LocacaoService(LocacaoRepository locacoes, ClienteService clientes, FrotaClient frota) {
        this.locacoes = locacoes;
        this.clientes = clientes;
        this.frota = frota;
    }

    public List<Locacao> listar(StatusLocacao status, Long clienteId) {
        if (clienteId != null) return locacoes.findByClienteId(clienteId);
        return status == null ? locacoes.findAll() : locacoes.findByStatus(status);
    }

    public Locacao buscar(Long id) {
        return locacoes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Locacao " + id + " nao encontrada."));
    }

    @Transactional
    public Locacao reservar(ReservaRequest r) {
        if (!r.dataFimPrevista().isAfter(r.dataInicio())) {
            throw new RegraNegocioException("dataFimPrevista deve ser posterior a dataInicio.");
        }
        Cliente cliente = clientes.buscar(r.clienteId());
        if (cliente.getValidadeCnh().isBefore(r.dataFimPrevista())) {
            throw new RegraNegocioException("CNH do cliente vence em " + cliente.getValidadeCnh() + ", antes do fim da locacao.");
        }
        VeiculoFrota veiculo = frota.buscarVeiculo(r.veiculoId());
        if (!"DISPONIVEL".equals(veiculo.status())) {
            throw new ConflitoException("Veiculo " + veiculo.id() + " esta " + veiculo.status() + " e nao pode ser reservado.");
        }

        Locacao l = new Locacao();
        l.setCliente(cliente);
        l.setVeiculoId(veiculo.id());
        // Copia placa e precos: mudancas futuras na frota nao alteram o contrato
        l.setVeiculoPlaca(veiculo.placa());
        l.setValorDiaria(veiculo.valorDiaria());
        l.setPercentualMultaAtraso(veiculo.percentualMultaAtraso());
        l.setDataInicio(r.dataInicio());
        l.setDataFimPrevista(r.dataFimPrevista());
        l.setStatus(StatusLocacao.RESERVADA);
        l.setValorDiarias(CalculoLocacao.diarias(r.dataInicio(), r.dataFimPrevista(), veiculo.valorDiaria()));
        l.setValorMulta(BigDecimal.ZERO.setScale(2));
        l.setValorTotal(l.getValorDiarias());
        Locacao salva = locacoes.saveAndFlush(l);
        frota.alterarStatus(veiculo.id(), "RESERVADO");
        return salva;
    }

    @Transactional
    public Locacao retirar(Long id, LocalDate data) {
        Locacao l = buscar(id);
        exigirStatus(l, StatusLocacao.RESERVADA, "retirada");
        LocalDate dia = data != null ? data : LocalDate.now();
        if (dia.isBefore(l.getDataInicio())) throw new RegraNegocioException("Retirada antes da data de inicio (" + l.getDataInicio() + ").");
        if (l.getCliente().getValidadeCnh().isBefore(dia)) throw new RegraNegocioException("CNH do cliente esta vencida.");
        l.setDataRetirada(dia);
        l.setStatus(StatusLocacao.EM_ANDAMENTO);
        Locacao salva = locacoes.saveAndFlush(l);
        frota.alterarStatus(l.getVeiculoId(), "LOCADO");
        return salva;
    }

    @Transactional
    public Locacao devolver(Long id, LocalDate data) {
        Locacao l = buscar(id);
        exigirStatus(l, StatusLocacao.EM_ANDAMENTO, "devolucao");
        LocalDate dia = data != null ? data : LocalDate.now();
        if (dia.isBefore(l.getDataRetirada())) throw new RegraNegocioException("Devolucao antes da retirada (" + l.getDataRetirada() + ").");
        BigDecimal multa = CalculoLocacao.multa(l.getDataFimPrevista(), dia, l.getValorDiaria(), l.getPercentualMultaAtraso());
        l.setDataDevolucao(dia);
        l.setValorMulta(multa);
        l.setValorTotal(l.getValorDiarias().add(multa));
        l.setStatus(StatusLocacao.FINALIZADA);
        Locacao salva = locacoes.saveAndFlush(l);
        frota.alterarStatus(l.getVeiculoId(), "DISPONIVEL");
        return salva;
    }

    @Transactional
    public Locacao cancelar(Long id) {
        Locacao l = buscar(id);
        exigirStatus(l, StatusLocacao.RESERVADA, "cancelamento");
        l.setStatus(StatusLocacao.CANCELADA);
        Locacao salva = locacoes.saveAndFlush(l);
        frota.alterarStatus(l.getVeiculoId(), "DISPONIVEL");
        return salva;
    }

    private void exigirStatus(Locacao l, StatusLocacao esperado, String operacao) {
        if (l.getStatus() != esperado) {
            throw new ConflitoException("Locacao " + l.getId() + " esta " + l.getStatus() + "; " + operacao + " exige " + esperado + ".");
        }
    }
}
