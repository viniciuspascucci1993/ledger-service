package com.viniciuspascucci.ledger.application.idempotencia;

import java.time.Instant;
import java.util.UUID;

public class ChaveIdempotencia {

    private final String chave;
    private final String hashRequisicao;
    private final UUID lancamentoId;
    private final Instant criadoEm;

    public ChaveIdempotencia(String chave, String hashRequisicao, UUID lancamentoId, Instant criadoEm) {
        this.chave = chave;
        this.hashRequisicao = hashRequisicao;
        this.lancamentoId = lancamentoId;
        this.criadoEm = criadoEm;
    }

    public String getChave() {
        return chave;
    }

    public String getHashRequisicao() {
        return hashRequisicao;
    }

    public UUID getLancamentoId() {
        return lancamentoId;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
