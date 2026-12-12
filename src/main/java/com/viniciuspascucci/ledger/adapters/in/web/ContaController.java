package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.adapters.in.web.response.ExtratoResponse;
import com.viniciuspascucci.ledger.adapters.in.web.response.ItemExtratoResponse;
import com.viniciuspascucci.ledger.adapters.in.web.response.SaldoResponse;
import com.viniciuspascucci.ledger.application.port.in.ConsultarExtratoUseCase;
import com.viniciuspascucci.ledger.application.port.in.ConsultarSaldoUseCase;
import com.viniciuspascucci.ledger.domain.CursorExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;
import com.viniciuspascucci.ledger.domain.SaldoConta;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/contas")
public class ContaController {

    private final ConsultarSaldoUseCase consultarSaldoUseCase;
    private final ConsultarExtratoUseCase consultarExtratoUseCase;

    public ContaController(ConsultarSaldoUseCase consultarSaldoUseCase,
                           ConsultarExtratoUseCase consultarExtratoUseCase) {
        this.consultarSaldoUseCase = consultarSaldoUseCase;
        this.consultarExtratoUseCase = consultarExtratoUseCase;
    }

    @GetMapping("/{contaId}/saldo")
    ResponseEntity<SaldoResponse> consultarSaldo(@PathVariable UUID contaId) {
        SaldoConta saldoConta = consultarSaldoUseCase.consultar(contaId);
        return ResponseEntity.ok(SaldoResponse.from(saldoConta));
    }

    @GetMapping("/{contaId}/extrato")
    ResponseEntity<ExtratoResponse> consultarExtrato(@PathVariable UUID contaId,
                         @RequestParam(required = false) String cursor,
                         @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho) {
        CursorExtrato cursorExtrato = cursor == null ? null : CursorExtratoCodec.decodificar(cursor);
        PaginaExtrato pagina = consultarExtratoUseCase.consultar(contaId, cursorExtrato, tamanho);
        String proximo = pagina.getProximoCursor() == null
                ? null
                : CursorExtratoCodec.codificar(pagina.getProximoCursor());
        return  ResponseEntity.ok(ExtratoResponse.from(pagina, proximo));
    }
}
