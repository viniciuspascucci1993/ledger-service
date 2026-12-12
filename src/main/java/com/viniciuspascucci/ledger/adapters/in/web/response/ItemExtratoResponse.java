package com.viniciuspascucci.ledger.adapters.in.web.response;

import com.viniciuspascucci.ledger.domain.ItemExtrato;
import com.viniciuspascucci.ledger.domain.TipoPartida;

import java.time.Instant;
import java.util.UUID;

public record ItemExtratoResponse(
        UUID partidaId, UUID lancamentoId, TipoPartida tipo,
        long valorEmCentavos, Instant criadoEm) {
    public static ItemExtratoResponse from(ItemExtrato item) {
        return new ItemExtratoResponse(
                item.getPartidaId(),
                item.getLancamentoId(),
                item.getTipo(),
                item.getValorEmCentavos(),
                item.getCriadoEm());
    }
}
