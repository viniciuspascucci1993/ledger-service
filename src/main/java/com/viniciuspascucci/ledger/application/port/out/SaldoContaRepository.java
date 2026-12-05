package com.viniciuspascucci.ledger.application.port.out;

import com.viniciuspascucci.ledger.domain.SaldoConta;

import java.util.UUID;

public interface SaldoContaRepository {

    SaldoConta calcularSaldo(UUID contaId);
}
