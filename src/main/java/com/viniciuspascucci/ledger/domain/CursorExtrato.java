package com.viniciuspascucci.ledger.domain;

import java.time.Instant;
import java.util.UUID;

public class CursorExtrato {

    private final UUID id;
    private final Instant criadoEm;

    public CursorExtrato(UUID id, Instant criadoEm) {
        this.id = id;
        this.criadoEm = criadoEm;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
