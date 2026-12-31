package br.edu.pos.locadora.locacoes.dto;

import java.math.BigDecimal;

/** Parte da resposta do frota-service usada aqui. */
public record VeiculoFrota(Long id, String placa, String status, BigDecimal valorDiaria, BigDecimal percentualMultaAtraso) { }
