package com.viniciuspascucci.ledger.adapters.in.web.response;
import com.viniciuspascucci.ledger.domain.SaldoConta;

import java.util.UUID;

public record SaldoResponse(UUID contaId,
                            long totalDebitosEmCentavos,
                            long totalCreditosEmCentavos,
                            long saldoEmCentavos) {

    public static SaldoResponse from(SaldoConta saldoConta) {
        return new SaldoResponse(
                saldoConta.getContaId(),
                saldoConta.getTotalDebitosEmCentavos(),
                saldoConta.getTotalCreditosEmCentavos(),
                saldoConta.getSaldoEmCentavos());
    }
}
