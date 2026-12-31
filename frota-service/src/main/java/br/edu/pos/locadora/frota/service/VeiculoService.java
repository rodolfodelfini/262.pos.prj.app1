package br.edu.pos.locadora.frota.service;

import br.edu.pos.locadora.frota.dto.VeiculoRequest;
import br.edu.pos.locadora.frota.exception.ConflitoException;
import br.edu.pos.locadora.frota.exception.RecursoNaoEncontradoException;
import br.edu.pos.locadora.frota.model.StatusVeiculo;
import br.edu.pos.locadora.frota.model.Veiculo;
import br.edu.pos.locadora.frota.repository.VeiculoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VeiculoService {
    private final VeiculoRepository veiculos;
    private final CategoriaService categorias;

    public VeiculoService(VeiculoRepository veiculos, CategoriaService categorias) {
        this.veiculos = veiculos;
        this.categorias = categorias;
    }

    public List<Veiculo> listar(StatusVeiculo status) {
        return status == null ? veiculos.findAll() : veiculos.findByStatus(status);
    }

    public Veiculo buscar(Long id) {
        return veiculos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Veiculo " + id + " nao encontrado."));
    }

    @Transactional
    public Veiculo criar(VeiculoRequest r) {
        if (veiculos.existsByPlaca(r.placa())) throw new ConflitoException("Ja existe veiculo com a placa " + r.placa() + ".");
        Veiculo v = new Veiculo();
        aplicar(v, r);
        return veiculos.save(v);
    }

    @Transactional
    public Veiculo atualizar(Long id, VeiculoRequest r) {
        Veiculo v = buscar(id);
        if (veiculos.existsByPlacaAndIdNot(r.placa(), id)) throw new ConflitoException("Ja existe veiculo com a placa " + r.placa() + ".");
        aplicar(v, r);
        return veiculos.save(v);
    }

    @Transactional
    public Veiculo alterarStatus(Long id, StatusVeiculo status) {
        Veiculo v = buscar(id);
        v.setStatus(status);
        return veiculos.save(v);
    }

    @Transactional
    public void excluir(Long id) {
        Veiculo v = buscar(id);
        if (v.getStatus() == StatusVeiculo.RESERVADO || v.getStatus() == StatusVeiculo.LOCADO) {
            throw new ConflitoException("Veiculo " + id + " esta " + v.getStatus() + " e nao pode ser excluido.");
        }
        veiculos.delete(v);
    }

    private void aplicar(Veiculo v, VeiculoRequest r) {
        v.setPlaca(r.placa());
        v.setMarca(r.marca().trim());
        v.setModelo(r.modelo().trim());
        v.setAno(r.ano());
        v.setQuilometragem(r.quilometragem());
        v.setCategoria(categorias.buscar(r.categoriaId()));
    }
}
