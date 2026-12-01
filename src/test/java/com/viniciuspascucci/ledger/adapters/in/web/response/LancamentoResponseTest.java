package com.viniciuspascucci.ledger.adapters.in.web.response;

import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LancamentoResponseTest {

    @Test
    @DisplayName("Deveria converter o lançamento mantendo id, data e todas as partidas")
    void deveConverterLancamentoMantendoIdDataEPartidas() {
        // Arrange
        var lancamento = Lancamento.criar(List.of(
                Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));
        //Act
        var response = LancamentoResponse.from(lancamento);

        //Assert
        assertEquals(lancamento.getId(), response.id());
        assertEquals(lancamento.getCriadoEm(), response.criadoEm());
        assertEquals(lancamento.getPartidas().size(), response.partidas().size());

        var partidaOriginal = lancamento.getPartidas().get(0);
        var partidaResponse = response.partidas().get(0);

        assertEquals(partidaOriginal.getId(), partidaResponse.id());
        assertEquals(partidaOriginal.getContaId(), partidaResponse.contaId());
        assertEquals(partidaOriginal.getTipoPartida(), partidaResponse.tipo());
        assertEquals(partidaOriginal.getValorEmCentavos(), partidaResponse.valorEmCentavos());
    }
}
