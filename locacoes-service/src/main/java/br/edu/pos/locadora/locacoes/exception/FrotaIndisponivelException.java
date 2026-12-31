package br.edu.pos.locadora.locacoes.exception;

/** Fallback: o frota-service nao respondeu ou o circuito esta aberto -> 503. */
public class FrotaIndisponivelException extends RuntimeException {
    public FrotaIndisponivelException(String msg, Throwable causa) { super(msg, causa); }
}
