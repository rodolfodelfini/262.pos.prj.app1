package br.edu.pos.locadora.frota.dto;

import br.edu.pos.locadora.frota.model.StatusVeiculo;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull StatusVeiculo status) { }
