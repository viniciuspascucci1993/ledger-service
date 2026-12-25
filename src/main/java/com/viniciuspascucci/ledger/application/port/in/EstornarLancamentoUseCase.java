package com.viniciuspascucci.ledger.application.port.in;

import com.viniciuspascucci.ledger.domain.Lancamento;

import java.util.UUID;

public interface EstornarLancamentoUseCase {
    Lancamento estornar(UUID lancamentoId, String idempotencyKey);
}
