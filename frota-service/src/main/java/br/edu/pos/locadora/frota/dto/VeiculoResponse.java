package br.edu.pos.locadora.frota.dto;

import br.edu.pos.locadora.frota.model.StatusVeiculo;
import br.edu.pos.locadora.frota.model.Veiculo;
import java.math.BigDecimal;

/** Inclui diaria e multa da categoria, que o locacoes-service copia na reserva. */
public record VeiculoResponse(Long id, String placa, String marca, String modelo, Integer ano, Integer quilometragem,
                              StatusVeiculo status, Long categoriaId, String categoriaNome,
                              BigDecimal valorDiaria, BigDecimal percentualMultaAtraso) {
    public static VeiculoResponse de(Veiculo v) {
        var c = v.getCategoria();
        return new VeiculoResponse(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getAno(), v.getQuilometragem(),
                v.getStatus(), c.getId(), c.getNome(), c.getValorDiaria(), c.getPercentualMultaAtraso());
    }
}
