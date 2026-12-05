package com.viniciuspascucci.ledger.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SaldoContaTest {

    @Test
    @DisplayName("Deve calcular saldo como debito - credito")
    void deveCalcularSaldoComoDebitosMenosCreditos() {
        var saldo = new SaldoConta(UUID.randomUUID(), 7000, 3000);
        long resultado = saldo.getSaldoEmCentavos();
        assertEquals(4000, resultado);
    }

    @Test
    @DisplayName("Deve ter saldo zerado quando não houver movimento")
    void deveTerSaldoZeroQuandoNaoHaMovimento() {
        var saldo = new SaldoConta(UUID.randomUUID(), 0, 0);
        long resultado = saldo.getSaldoEmCentavos();
        assertEquals(0, resultado);
    }

    @Test
    @DisplayName("Deve ter saldo negativo quando os creditos forem superiores aos debitos")
    void deveTerSaldoNegativoQuandoCreditosSuperamDebitos() {
        var saldo = new SaldoConta(UUID.randomUUID(), 1000, 5000);
        long resultado = saldo.getSaldoEmCentavos();
        assertEquals(-4000, resultado);

    }
}
