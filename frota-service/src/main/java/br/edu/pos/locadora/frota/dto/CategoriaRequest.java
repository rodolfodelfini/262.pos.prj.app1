package br.edu.pos.locadora.frota.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CategoriaRequest(
        @NotBlank @Size(max = 60) String nome,
        @Size(max = 255) String descricao,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) BigDecimal valorDiaria,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") @Digits(integer = 3, fraction = 2) BigDecimal percentualMultaAtraso) { }
