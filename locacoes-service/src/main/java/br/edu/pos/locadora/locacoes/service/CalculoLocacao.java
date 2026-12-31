package br.edu.pos.locadora.locacoes.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Regras de valor: diarias e multa de atraso. */
public final class CalculoLocacao {
    private CalculoLocacao() { }

    /** Diarias = numero de dias do periodo x valor da diaria. */
    public static BigDecimal diarias(LocalDate inicio, LocalDate fim, BigDecimal valorDiaria) {
        long dias = ChronoUnit.DAYS.between(inicio, fim);
        return valorDiaria.multiply(BigDecimal.valueOf(dias)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Multa = dias de atraso x diaria x (1 + percentual / 100). Zero se nao houver atraso. */
    public static BigDecimal multa(LocalDate fimPrevista, LocalDate devolucao, BigDecimal valorDiaria, BigDecimal percentual) {
        long atraso = Math.max(0, ChronoUnit.DAYS.between(fimPrevista, devolucao));
        BigDecimal fator = BigDecimal.ONE.add(percentual.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        return valorDiaria.multiply(BigDecimal.valueOf(atraso)).multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }
}
