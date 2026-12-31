package br.edu.pos.locadora.locacoes.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ClienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "deve ter 11 digitos") String cpf,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String telefone,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "deve ter 11 digitos") String cnh,
        @NotNull LocalDate validadeCnh) { }
