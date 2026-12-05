package com.viniciuspascucci.ledger.domain;

import java.util.UUID;

public class SaldoConta {

    private final UUID id;
    private final long totalDebitosEmCentavos;
    private final long totalCreditosEmCentavos;

    public SaldoConta(UUID id, long totalDebitosEmCentavos, long totalCreditosEmCentavos) {
        this.id = id;
        this.totalDebitosEmCentavos = totalDebitosEmCentavos;
        this.totalCreditosEmCentavos = totalCreditosEmCentavos;
    }

    public UUID getId() {
        return id;
    }

    public long getTotalDebitosEmCentavos() {
        return totalDebitosEmCentavos;
    }

    public long getTotalCreditosEmCentavos() {
        return totalCreditosEmCentavos;
    }

    public long getSaldoEmCentavos() {
        return totalDebitosEmCentavos - totalCreditosEmCentavos;
    }
}
