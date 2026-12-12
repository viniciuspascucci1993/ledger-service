package com.viniciuspascucci.ledger.domain;

import java.util.List;

public class PaginaExtrato {

    private final List<ItemExtrato> itens;
    private final CursorExtrato proximoCursor;

    public PaginaExtrato(List<ItemExtrato> itens, CursorExtrato proximoCursor) {
        this.itens = List.copyOf(itens);
        this.proximoCursor = proximoCursor;
    }

    public List<ItemExtrato> getItens() {
        return itens;
    }

    public CursorExtrato getProximoCursor() {
        return proximoCursor;
    }
}
