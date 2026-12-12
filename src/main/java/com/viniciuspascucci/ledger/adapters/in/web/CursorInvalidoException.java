package com.viniciuspascucci.ledger.adapters.in.web;

public class CursorInvalidoException extends RuntimeException {

    CursorInvalidoException(String cursor) {
        super("Cursor Inválido: " + cursor);
    }
}
