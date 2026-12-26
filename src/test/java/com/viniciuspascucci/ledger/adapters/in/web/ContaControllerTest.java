package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.application.port.in.ConsultarExtratoUseCase;
import com.viniciuspascucci.ledger.application.port.in.ConsultarSaldoUseCase;
import com.viniciuspascucci.ledger.domain.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@WebMvcTest(ContaController.class)
public class ContaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultarSaldoUseCase consultarSaldo;

    @MockitoBean
    private ConsultarExtratoUseCase consultarExtrato;

    @Test
    @DisplayName("GET do saldo deveria retornar 200 com os totais e o saldo")
    void deveRetornarSaldoDaConta() throws Exception {
        UUID contaId = UUID.randomUUID();
        when(consultarSaldo.consultar(contaId)).thenReturn(new SaldoConta(
                contaId, 7000, 3000));
        mockMvc.perform(get("/v1/contas/{id}/saldo", contaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contaId").value(contaId.toString()))
                .andExpect(jsonPath("$.totalDebitosEmCentavos").value(7000))
                .andExpect(jsonPath("$.totalCreditosEmCentavos").value(3000))
                .andExpect(jsonPath("$.saldoEmCentavos").value(4000));
    }

    @Test
    @DisplayName("Deve retornar primeira pagina com proximo cursor")
    void deveRetornarPrimeiraPaginaComProximoCursor() throws Exception {
        UUID contaId = UUID.randomUUID();
        var item = new ItemExtrato(UUID.randomUUID(), UUID.randomUUID(), TipoPartida.DEBITO,
                5000, Instant.parse("2026-12-12T10:00:00Z"));
        var proximo = new CursorExtrato(item.getPartidaId(), item.getCriadoEm());

        when(consultarExtrato.consultar(contaId, null, 20)).thenReturn(new PaginaExtrato(
                List.of(item), proximo));

        mockMvc.perform(get("/v1/contas/{id}/extrato", contaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].valorEmCentavos").value(5000))
                .andExpect(jsonPath("$.proximoCursor").value(CursorExtratoCodec.codificar(proximo)));
    }

    @Test
    @DisplayName("Deve Retornar 400 quando tamanho for maior que 100")
    void deveRetornar400QuandoTamanhoMaiorQue100() throws Exception{
        UUID contaId = UUID.randomUUID();

        mockMvc.perform(get("/v1/contas/{id}/extrato", contaId).param("tamanho", "500"))
                .andExpect(status().isBadRequest());
        verify(consultarExtrato, never()).consultar(any(), any(), anyInt());
    }

    @Test
    @DisplayName("Deve Retornar 400 quando cursor for inválido")
    void deveRetornar400QuandoCursorInvalido() throws Exception {
        UUID contaId = UUID.randomUUID();

        mockMvc.perform(get("/v1/contas/{id}/extrato", contaId).param("cursor", "abc!!!"))
                .andExpect(status().isBadRequest());
        verify(consultarExtrato, never()).consultar(any(), any(), anyInt());
    }

    @Test
    @DisplayName("Extrato com tamanho acima do máximo deveria retornar 400 com detail amigável")
    void deveRetornar400QuandoTamanhoAcimaDoMaximo() throws Exception {
        mockMvc.perform(get("/v1/contas/{contaId}/extrato", UUID.randomUUID())
                        .param("tamanho", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Parâmetro inválido"))
                .andExpect(jsonPath("$.detail").value(containsString("tamanho")));

        verify(consultarExtrato, never()).consultar(any(), any(), anyInt());
    }
}
