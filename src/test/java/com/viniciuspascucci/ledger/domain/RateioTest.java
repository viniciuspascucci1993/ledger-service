package com.viniciuspascucci.ledger.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RateioTest {

    @Test
    @DisplayName("Deveria dividir igualmente quando não há resto")
    void deveDividirIgualmenteQuandoNaoHaResto() {
        var partes = Rateio.dividir(900, 3);
        assertEquals(List.of(300L, 300L, 300L), partes);
    }

    @Test
    @DisplayName("Deveria dar o centavo que sobra para a primeira parte")
    void deveDarCentavoQueSobraParaPrimeiraParte() {
        var partes = Rateio.dividir(1000, 3);
        assertEquals(List.of(334L, 333L, 333L), partes);
    }

    @Test
    @DisplayName("Deve distribuir resto um centavo por vez nas primeiras partes")
    void deveDistribuirRestoUmCentavoPorVezNasPrimeirasPartes() {
        var partes = Rateio.dividir(1000, 6);
        assertEquals(List.of(167L, 167L, 167L, 167L, 166L, 166L), partes);
    }

    @Test
    @DisplayName("Deve Manter Soma igual ao total")
    void deveManterSomaIgualAoTotal() {
        var partes = Rateio.dividir(1000, 7);
        var somaResult = partes.stream().mapToLong(Long::longValue).sum();
        assertEquals(1000L, somaResult);
    }

    @Test
    @DisplayName("Não deve dividir em zero partes")
    void naoDeveDividirEmZeroPartes() {
        assertThrows(IllegalArgumentException.class, () -> Rateio.dividir(100, 0));
    }

}
