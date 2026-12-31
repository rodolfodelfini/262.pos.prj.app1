package br.edu.pos.locadora.locacoes.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ReservaRequest(
        @NotNull @Positive Long clienteId,
        @NotNull @Positive Long veiculoId,
        @NotNull @FutureOrPresent LocalDate dataInicio,
        @NotNull @Future LocalDate dataFimPrevista) { }
