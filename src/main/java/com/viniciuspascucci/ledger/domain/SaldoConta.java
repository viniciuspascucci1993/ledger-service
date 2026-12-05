package com.viniciuspascucci.ledger.domain;

import java.util.UUID;

public class SaldoConta {

    private final UUID contaId;
    private final long totalDebitosEmCentavos;
    private final long totalCreditosEmCentavos;

    public SaldoConta(UUID contaId, long totalDebitosEmCentavos, long totalCreditosEmCentavos) {
        this.contaId = contaId;
        this.totalDebitosEmCentavos = totalDebitosEmCentavos;
        this.totalCreditosEmCentavos = totalCreditosEmCentavos;
    }

    public UUID getContaId() {
        return contaId;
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
