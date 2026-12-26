package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.application.port.in.BuscarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.EstornarLancamentoUseCase;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.LancamentoDesequilibradoException;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LancamentoController.class)
public class LancamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarLancamentoUseCase criarLancamentoUseCase;

    @MockitoBean
    private BuscarLancamentoUseCase buscarLancamentoUseCase;

    @MockitoBean
    private EstornarLancamentoUseCase estornarLancamentoUseCase;

    private static final String CORPO_VALIDO = """
            {
              "partidas": [
                { "contaId": "11111111-1111-1111-1111-111111111111", "tipo": "DEBITO",  "valorEmCentavos": 5000 },
                { "contaId": "22222222-2222-2222-2222-222222222222", "tipo": "CREDITO", "valorEmCentavos": 5000 }
              ]
            }
            """;


    @Test
    @DisplayName("POST válido deveria retornar 201 com Location e id")
    void deveRetornar201ComLocation() throws Exception {
        var lancamento = Lancamento.criar(List.of(
                Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));

        when(criarLancamentoUseCase.criar(any())).thenReturn(lancamento);

        mockMvc.perform(post("/v1/lancamentos")
                        .header("Idempotency-Key", "chave-teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/v1/lancamentos/" + lancamento.getId())))
                .andExpect(jsonPath("$.id").value(lancamento.getId().toString()));
    }

    @Test
    @DisplayName("Lançamento desequilibrado deveria retornar 422 com ProblemDetail")
    void deveRetornar422QuandoDesequilibrado() throws Exception {
        when(criarLancamentoUseCase.criar(any())).thenThrow(
                new LancamentoDesequilibradoException("Debitos (5000) diferentes de creditos (4000)"));

        mockMvc.perform(post("/v1/lancamentos")
                        .header("Idempotency-Key", "chave-teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().is(422))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Lançamento desequilibrado"))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    @DisplayName("Valor não numérico deveria retornar 400 sem chamar o caso de uso")
    void deveRetornar400QuandoValorInvalido() throws Exception {
    String corpoValido = CORPO_VALIDO.replaceFirst("5000", "\"abc\"");
        mockMvc.perform(post("/v1/lancamentos")
                        .header("Idempotency-Key", "chave-teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoValido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Corpo da requisição inválido"));

        verify(criarLancamentoUseCase, never()).criar(any());
    }

    @Test
    @DisplayName("Valor negativo deveria retornar 400 sem chamar o caso de uso")
    void deveRetornar400QuandoValorNegativo() throws Exception {
        String corpoNegativo = CORPO_VALIDO.replaceFirst("5000", "-100");

        mockMvc.perform(post("/v1/lancamentos")
                        .header("Idempotency-Key", "chave-teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoNegativo))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        verify(criarLancamentoUseCase, never()).criar(any());
    }

    @Test
    @DisplayName("GET de lançamento existente deveria retornar 200 com o lançamento")
    void deveRetornar200QuandoLancamentoExiste() throws Exception {
        var lancamento = Lancamento.criar(List.of(
                Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));

        when(buscarLancamentoUseCase.buscarPorId(lancamento.getId())).thenReturn(Optional.of(lancamento));
        mockMvc.perform(get("/v1/lancamentos/{id}", lancamento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(lancamento.getId().toString()))
                .andExpect(jsonPath("$.partidas.length()").value(2));
    }

    @Test
    @DisplayName("GET de lançamento inexistente deveria retornar 404 com ProblemDetail")
    void deveRetornar404QuandoLancamentoNaoExiste() throws Exception {
        UUID idInexistente = UUID.randomUUID();
        when(buscarLancamentoUseCase.buscarPorId(idInexistente)).thenReturn(Optional.empty());
        mockMvc.perform(get("/v1/lancamentos/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Lançamento não encontrado"));
    }

    @Test
    @DisplayName("GET com id que não é UUID deveria retornar 400 com detail amigável")
    void deveRetornar400QuandoIdNaoEUuid() throws Exception {
        mockMvc.perform(get("/v1/lancamentos/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("UUID")));

        verify(buscarLancamentoUseCase, never()).buscarPorId(any());
    }

    @Test
    @DisplayName("POST sem Idempotency-Key deveria retornar 400 sem chamar o caso de uso")
    void deveRetornar400SemIdempotencyKey() throws Exception {
        mockMvc.perform(post("/v1/lancamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        verify(criarLancamentoUseCase, never()).criar(any());
    }

    @Test
    @DisplayName("POST com Idempotency-Key reutilizada com corpo diferente deveria retornar 422")
    void deveRetornar422QuandoChaveReutilizada() throws Exception {
        // Arrange: ???
        when(criarLancamentoUseCase.criar(any())).thenThrow(
                new ChaveIdempotenciaConflitoException("chave-teste"));
        // Act: ???
        mockMvc.perform(post("/v1/lancamentos")
                        .header("Idempotency-Key", "chave-teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
        // Assert: ???
                .andExpect(status().is(422))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("chave-teste")))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    @DisplayName("Deve estornar e retornar 201 com location")
    void deveEstornarERetornar201ComLocation() throws Exception {
        var original = Lancamento.criar(List.of(Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));
        var estorno = original.estornar();
        when(estornarLancamentoUseCase.estornar(original.getId(), "chave-1")).thenReturn(estorno);

        mockMvc.perform(post("/v1/lancamentos/{id}/estorno", original.getId())
                .header("Idempotency-Key", "chave-1"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/v1/lancamentos/" + estorno.getId())))
                .andExpect(jsonPath("$.id").value(estorno.getId().toString()))
                .andExpect(jsonPath("$.estornoDe").value(original.getId().toString()));

    }

    @Test
    @DisplayName("Deve retornar 404 ao estornar lançamento inexistente")
    void deveRetornar404AoEstornarLancamentoInexistente() throws Exception {
        UUID id = UUID.randomUUID();
        when(estornarLancamentoUseCase.estornar(id, "chave-1")).thenThrow(new LancamentoNaoEncontradoException(id));

        mockMvc.perform(post("/v1/lancamentos/{id}/estorno", id)
                        .header("Idempotency-Key", "chave-1"))
                .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.title").value("Lançamento não encontrado"));
    }

    @Test
    @DisplayName("Deve retornar 422 quando estorno nao for permitido")
    void deveRetornar422QuandoEstornoNaoPermitido() throws Exception {
        UUID id = UUID.randomUUID();
        when(estornarLancamentoUseCase.estornar(id, "chave-1")).thenThrow(new EstornoNaoPermitidoException("Lançamento ja foi estornado: " + id));

        mockMvc.perform(post("/v1/lancamentos/{id}/estorno", id)
                        .header("Idempotency-Key", "chave-1"))
                .andExpect(status().is(422))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("Lançamento ja foi estornado: " + id)))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    @DisplayName("Deve retornar 400 ao estornar sem idempotency key")
    void deveRetornar400AoEstornarSemIdempotencyKey() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(post("/v1/lancamentos/{id}/estorno", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        verify(estornarLancamentoUseCase, never()).estornar(any(), any());
    }
}
