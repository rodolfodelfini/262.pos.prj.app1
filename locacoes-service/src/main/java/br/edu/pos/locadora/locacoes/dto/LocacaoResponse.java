package br.edu.pos.locadora.locacoes.dto;

import br.edu.pos.locadora.locacoes.model.Locacao;
import br.edu.pos.locadora.locacoes.model.StatusLocacao;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LocacaoResponse(Long id, Long clienteId, String clienteNome, Long veiculoId, String veiculoPlaca,
                              BigDecimal valorDiaria, BigDecimal percentualMultaAtraso, LocalDate dataInicio,
                              LocalDate dataFimPrevista, LocalDate dataRetirada, LocalDate dataDevolucao,
                              StatusLocacao status, BigDecimal valorDiarias, BigDecimal valorMulta, BigDecimal valorTotal) {
    public static LocacaoResponse de(Locacao l) {
        return new LocacaoResponse(l.getId(), l.getCliente().getId(), l.getCliente().getNome(), l.getVeiculoId(),
                l.getVeiculoPlaca(), l.getValorDiaria(), l.getPercentualMultaAtraso(), l.getDataInicio(),
                l.getDataFimPrevista(), l.getDataRetirada(), l.getDataDevolucao(), l.getStatus(),
                l.getValorDiarias(), l.getValorMulta(), l.getValorTotal());
    }
}
