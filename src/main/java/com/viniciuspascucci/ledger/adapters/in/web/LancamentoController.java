package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.adapters.in.web.request.CriarLancamentoRequest;
import com.viniciuspascucci.ledger.adapters.in.web.response.LancamentoResponse;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.application.port.in.BuscarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.EstornarLancamentoUseCase;
import com.viniciuspascucci.ledger.domain.Lancamento;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/v1/lancamentos")
public class LancamentoController {

    private final CriarLancamentoUseCase criarLancamentoUseCase;
    private final BuscarLancamentoUseCase buscarLancamentoUseCase;
    private final EstornarLancamentoUseCase estornarLancamentoUseCase;

    public LancamentoController(CriarLancamentoUseCase criarLancamentoUseCase,
                                BuscarLancamentoUseCase buscarLancamentoUseCase,
                                EstornarLancamentoUseCase estornarLancamentoUseCase) {
        this.criarLancamentoUseCase = criarLancamentoUseCase;
        this.buscarLancamentoUseCase = buscarLancamentoUseCase;
        this.estornarLancamentoUseCase = estornarLancamentoUseCase;
    }

    @PostMapping
    ResponseEntity<LancamentoResponse> criar(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CriarLancamentoRequest request) {
        Lancamento lancamento = criarLancamentoUseCase.criar(request.toCommand(idempotencyKey));

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(lancamento.getId())
                .toUri();

        return ResponseEntity.created(location).body(LancamentoResponse.from(lancamento));
    }

    @GetMapping("/{id}")
    ResponseEntity<LancamentoResponse> buscarPorId(@PathVariable("id") UUID id) {
        Lancamento lancamento = buscarLancamentoUseCase.buscarPorId(id)
                .orElseThrow(() -> new LancamentoNaoEncontradoException(id));

        return ResponseEntity.ok(LancamentoResponse.from(lancamento));
    }

    @PostMapping("/{lancamentoId}/estorno")
    ResponseEntity<LancamentoResponse> estornar(@PathVariable UUID lancamentoId,
                                                @RequestHeader("Idempotency-Key") String idempotencyKey) {
        Lancamento estornar = estornarLancamentoUseCase.estornar(lancamentoId, idempotencyKey);
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/v1/lancamentos/{id}")
                .buildAndExpand(estornar.getId())
                .toUri();
        return ResponseEntity.created(location).body(LancamentoResponse.from(estornar));
    }
}
