package com.viniciuspascucci.ledger.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class PartidaTest {

    @ParameterizedTest
    @EnumSource(TipoPartida.class)
    @DisplayName("Deveria reconstruir partida preservando o tipo")
    void deveReconstruirPartidaPreservandoTipo( TipoPartida tipoPartida ) {
        var partida = Partida.reconstruir(UUID.randomUUID(), UUID.randomUUID(),
                tipoPartida, 100);

        assertEquals(tipoPartida, partida.getTipoPartida());
    }

    @Test
    @DisplayName("Deve Inverter debitos em creditos mantendo conta e valor")
    void deveInverterDebitoEmCreditoMantendoContaEValor() {
        UUID conta = UUID.randomUUID();
        Partida original = Partida.debito(conta, 5000);

        var invertida = original.inverter();

        assertEquals(TipoPartida.CREDITO, invertida.getTipoPartida());
        assertEquals(conta, invertida.getContaId());
        assertEquals(5000, invertida.getValorEmCentavos());
        assertNotEquals(original.getId(), invertida.getId());
    }

    @Test
    @DisplayName("Deve Inverter creditos em debitos  mantendo conta e valor")
    void deveInverterCreditoEmDebitoMantendoContaEValor() {
        UUID conta = UUID.randomUUID();
        Partida original = Partida.credito(conta, 5000);

        var invertida = original.inverter();

        assertEquals(TipoPartida.DEBITO, invertida.getTipoPartida());
        assertEquals(conta, invertida.getContaId());
        assertEquals(5000, invertida.getValorEmCentavos());
        assertNotEquals(original.getId(), invertida.getId());
    }
}
