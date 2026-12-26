package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.adapters.in.web.response.ExtratoResponse;
import com.viniciuspascucci.ledger.adapters.in.web.response.SaldoResponse;
import com.viniciuspascucci.ledger.application.port.in.ConsultarExtratoUseCase;
import com.viniciuspascucci.ledger.application.port.in.ConsultarSaldoUseCase;
import com.viniciuspascucci.ledger.domain.CursorExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;
import com.viniciuspascucci.ledger.domain.SaldoConta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/contas")
@Tag(name = "Contas", description = "Saldo e extrato paginado por conta")
public class ContaController {

    private final ConsultarSaldoUseCase consultarSaldoUseCase;
    private final ConsultarExtratoUseCase consultarExtratoUseCase;

    public ContaController(ConsultarSaldoUseCase consultarSaldoUseCase,
                           ConsultarExtratoUseCase consultarExtratoUseCase) {
        this.consultarSaldoUseCase = consultarSaldoUseCase;
        this.consultarExtratoUseCase = consultarExtratoUseCase;
    }

    @Operation(
            summary = "Consulta o saldo de uma conta",
            description = "Calculado a partir das partidas. Uma conta sem movimento devolve saldo zero, e não 404.")
    @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    @ApiResponse(responseCode = "400", description = "Id informado não é um UUID válido")
    @GetMapping("/{contaId}/saldo")
    ResponseEntity<SaldoResponse> consultarSaldo(@PathVariable UUID contaId) {
        SaldoConta saldoConta = consultarSaldoUseCase.consultar(contaId);
        return ResponseEntity.ok(SaldoResponse.from(saldoConta));
    }

    @Operation(
            summary = "Consulta o extrato de uma conta",
            description = "Partidas da conta, das mais recentes para as mais antigas. "
                    + "Para a próxima página, envie o proximoCursor da resposta no parâmetro cursor. "
                    + "Quando proximoCursor vier nulo, não há mais itens.")
    @ApiResponse(responseCode = "200", description = "Página do extrato")
    @ApiResponse(responseCode = "400", description = "contaId não é um UUID, tamanho fora de 1 a 100 ou cursor inválido")
    @GetMapping("/{contaId}/extrato")
    ResponseEntity<ExtratoResponse> consultarExtrato(@PathVariable UUID contaId,
                         @Parameter(description = "Cursor opaco devolvido em proximoCursor da página anterior. Omitir na primeira página.")
                         @RequestParam(required = false) String cursor,

                         @Parameter(description = "Itens por página (1 a 100)")
                         @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho) {
        CursorExtrato cursorExtrato = cursor == null ? null : CursorExtratoCodec.decodificar(cursor);
        PaginaExtrato pagina = consultarExtratoUseCase.consultar(contaId, cursorExtrato, tamanho);
        String proximo = pagina.getProximoCursor() == null
                ? null
                : CursorExtratoCodec.codificar(pagina.getProximoCursor());
        return  ResponseEntity.ok(ExtratoResponse.from(pagina, proximo));
    }
}
