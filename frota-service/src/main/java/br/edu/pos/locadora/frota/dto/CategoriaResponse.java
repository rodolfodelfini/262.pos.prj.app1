package br.edu.pos.locadora.frota.dto;

import br.edu.pos.locadora.frota.model.Categoria;
import java.math.BigDecimal;

public record CategoriaResponse(Long id, String nome, String descricao, BigDecimal valorDiaria, BigDecimal percentualMultaAtraso) {
    public static CategoriaResponse de(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNome(), c.getDescricao(), c.getValorDiaria(), c.getPercentualMultaAtraso());
    }
}
