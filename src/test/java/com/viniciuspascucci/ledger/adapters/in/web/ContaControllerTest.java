package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.application.port.in.ConsultarSaldoUseCase;
import com.viniciuspascucci.ledger.domain.SaldoConta;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContaController.class)
public class ContaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultarSaldoUseCase consultarSaldo;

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
}
