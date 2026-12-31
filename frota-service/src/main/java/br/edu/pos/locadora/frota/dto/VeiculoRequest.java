package br.edu.pos.locadora.frota.dto;

import jakarta.validation.constraints.*;

public record VeiculoRequest(
        @NotBlank @Pattern(regexp = "[A-Z]{3}[0-9][A-Z0-9][0-9]{2}", message = "deve seguir o padrao ABC1D23 ou ABC1234") String placa,
        @NotBlank @Size(max = 50) String marca,
        @NotBlank @Size(max = 80) String modelo,
        @NotNull @Min(1990) @Max(2100) Integer ano,
        @NotNull @PositiveOrZero Integer quilometragem,
        @NotNull @Positive Long categoriaId) { }
