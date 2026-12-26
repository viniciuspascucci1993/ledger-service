package com.viniciuspascucci.ledger.application.exception;

public class ChaveIdempotenciaConflitoException extends RuntimeException {
    public ChaveIdempotenciaConflitoException(String chave) {
        super("A Idempotency-Key " + chave + " já foi usada em outra requisição");
    }
}
