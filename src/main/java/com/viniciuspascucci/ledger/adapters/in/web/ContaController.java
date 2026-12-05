package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.adapters.in.web.response.SaldoResponse;
import com.viniciuspascucci.ledger.application.port.in.ConsultarSaldoUseCase;
import com.viniciuspascucci.ledger.domain.SaldoConta;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/contas")
public class ContaController {

    private final ConsultarSaldoUseCase consultarSaldoUseCase;

    public ContaController(ConsultarSaldoUseCase consultarSaldoUseCase) {
        this.consultarSaldoUseCase = consultarSaldoUseCase;
    }

    @GetMapping("/{contaId}/saldo")
    ResponseEntity<SaldoResponse> consultarSaldo(@PathVariable UUID contaId) {
        SaldoConta saldoConta = consultarSaldoUseCase.consultar(contaId);
        return ResponseEntity.ok(SaldoResponse.from(saldoConta));
    }
}
