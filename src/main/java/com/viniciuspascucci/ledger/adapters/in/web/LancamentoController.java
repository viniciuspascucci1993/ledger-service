package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.adapters.in.web.request.CriarLancamentoRequest;
import com.viniciuspascucci.ledger.adapters.in.web.response.LancamentoResponse;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.application.port.in.BuscarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.EstornarLancamentoUseCase;
import com.viniciuspascucci.ledger.domain.Lancamento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/v1/lancamentos")
@Tag(name = "Lançamentos", description = "Criação, consulta e estorno de lançamentos contábeis")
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

    @Operation(
            summary = "Cria um lançamento",
            description = "A soma dos débitos precisa ser igual à dos créditos. "
                    + " Reenviar a mesma Idempotency-Key com o mesmo corpo devolve o lançamento já criado, sem duplicar.")
    @ApiResponse(responseCode = "201", description = "Lançamento criado")
    @ApiResponse(responseCode = "400", description = "Lançamento com corpo inválido ou com valor negativo ou sem header de idempotencia")
    @ApiResponse(responseCode = "422", description = "Lançamento desequilibrado ou Idempotency-Key reutilizada com outro corpo")
    @PostMapping
    ResponseEntity<LancamentoResponse> criar(
            @Parameter(description = "Identificador único da operação, gerado pelo cliente (ex.: UUID). "
                    + "Reenviar a mesma chave devolve o resultado da primeira chamada. Válida por 24h.")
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

    @Operation(
            summary = "Busca um lançamento por id")
    @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    @ApiResponse(responseCode = "400", description = "Id informado não é um UUID válido")
    @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    @GetMapping("/{id}")
    ResponseEntity<LancamentoResponse> buscarPorId(@PathVariable("id") UUID id) {
        Lancamento lancamento = buscarLancamentoUseCase.buscarPorId(id)
                .orElseThrow(() -> new LancamentoNaoEncontradoException(id));

        return ResponseEntity.ok(LancamentoResponse.from(lancamento));
    }

    @Operation(
            summary = "Estorna um lançamento",
            description = "Cria um novo lançamento com as partidas invertidas. O original não é alterado.")
    @ApiResponse(responseCode = "201", description = "Estorno criado (ou devolvido, em caso de replay)")
    @ApiResponse(responseCode = "400", description = "Sem o header Idempotency-Key ou lancamentoId não é um UUID válido")
    @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Lançamento já estornado, é um estorno, ou chave reutilizada em outra requisição")
    @PostMapping("/{lancamentoId}/estorno")
    ResponseEntity<LancamentoResponse> estornar(@PathVariable UUID lancamentoId,

                                                @Parameter(description = "Identificador único da operação, gerado pelo cliente (ex.: UUID). "
                                                        + "Reenviar a mesma chave devolve o resultado da primeira chamada. Válida por 24h.")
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
