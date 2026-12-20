package com.viniciuspascucci.ledger.domain;

public class EstornoNaoPermitidoException extends RuntimeException {

    public EstornoNaoPermitidoException(String message) {
        super(message);
    }
}
