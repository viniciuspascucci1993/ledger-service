package com.viniciuspascucci.ledger.domain;

import java.time.Instant;
import java.util.UUID;

public class ItemExtrato {

    private final UUID partidaId;
    private final UUID lancamentoId;
    private final TipoPartida tipo;
    private final long valorEmCentavos;
    private final Instant criadoEm;

    public ItemExtrato(UUID partidaId, UUID lancamentoId, TipoPartida tipo, long valorEmCentavos, Instant criadoEm) {
        this.partidaId = partidaId;
        this.lancamentoId = lancamentoId;
        this.tipo = tipo;
        this.valorEmCentavos = valorEmCentavos;
        this.criadoEm = criadoEm;
    }

    public UUID getPartidaId() {
        return partidaId;
    }

    public UUID getLancamentoId() {
        return lancamentoId;
    }

    public TipoPartida getTipo() {
        return tipo;
    }

    public long getValorEmCentavos() {
        return valorEmCentavos;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
