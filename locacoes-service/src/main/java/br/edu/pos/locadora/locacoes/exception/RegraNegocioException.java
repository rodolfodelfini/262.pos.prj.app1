package br.edu.pos.locadora.locacoes.exception;

/** Regra de negocio violada (ex.: CNH vencida) -> 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String msg) { super(msg); }
}
