package br.edu.pos.locadora.locacoes.dto;

import java.time.LocalDate;

/** Data opcional da retirada ou devolucao; se ausente, usa hoje. */
public record DataRequest(LocalDate data) { }
