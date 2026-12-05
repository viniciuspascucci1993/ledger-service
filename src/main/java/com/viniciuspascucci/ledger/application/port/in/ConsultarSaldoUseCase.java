package com.viniciuspascucci.ledger.application.port.in;

import com.viniciuspascucci.ledger.domain.SaldoConta;

import java.util.UUID;

public interface ConsultarSaldoUseCase {
    SaldoConta consultar(UUID contaId);
}
