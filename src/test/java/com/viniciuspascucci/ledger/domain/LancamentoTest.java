package com.viniciuspascucci.ledger.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class LancamentoTest {

    @Test
    @DisplayName("Deveria aceitar lançamento equilibrado")
    void deveAceitarLancamentoEquilibrado() {
        var debito = Partida.debito(UUID.randomUUID(), 100);
        var credito = Partida.credito(UUID.randomUUID(), 100);

        assertDoesNotThrow(() -> Lancamento.criar(List.of(debito, credito)));
    }

    @Test
    @DisplayName("Deveria aceitar lançamento com múltiplas partidas")
    void deveAceitarLancamentoComMultiplasPartidas() {
        var debito = Partida.debito(UUID.randomUUID(), 100);
        var credito = Partida.credito(UUID.randomUUID(), 60);
        var credito2 = Partida.credito(UUID.randomUUID(), 40);

        assertDoesNotThrow(() -> Lancamento.criar(List.of(debito, credito, credito2)));
    }


    @Test
    @DisplayName("Deveria rejeitar lançamento desequilibrado")
    void deveRejeitarLancamentoDesequilibrado() {
        var debito = Partida.debito(UUID.randomUUID(), 100);
        var credito = Partida.credito(UUID.randomUUID(), 90);

        assertThrows(LancamentoDesequilibradoException.class,
                () -> Lancamento.criar(List.of(debito, credito)));
    }

    @Test
    @DisplayName("Deveria rejeitar lançamento com uma partida apenas")
    void deveRejeitarLancamentoComUmaPartida() {
        var debito = Partida.debito(UUID.randomUUID(), 100);

        assertThrows(LancamentoDesequilibradoException.class,
                () -> Lancamento.criar(List.of(debito)));
    }

    @Test
    @DisplayName("Deveria rejeitar lançamento sem credito")
    void deveRejeitarLancamentoSemCredito() {
        var debito = Partida.debito(UUID.randomUUID(), 100);
        var debito2 = Partida.debito(UUID.randomUUID(), 100);

        assertThrows(LancamentoDesequilibradoException.class,
                () -> Lancamento.criar(List.of(debito, debito2)));
    }

    @Test
    @DisplayName("Deveria rejeitar partida com valor zerado")
    void deveRejeitarPartidaComValorZero() {
        assertThrows(IllegalArgumentException.class,
                () -> Partida.debito(UUID.randomUUID(), 0));
    }

    @Test
    @DisplayName("Deveria rejeitar partida com valor negativo")
    void deveRejeitarPartidaComValorNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> Partida.debito(UUID.randomUUID(), -100));
    }

    @Test
    @DisplayName("Deveria gerar id e data de criação ao criar lançamento")
    void deveGerarIdECriadoEmAoCriar() {
        var debito = Partida.debito(UUID.randomUUID(), 100);
        var credito = Partida.credito(UUID.randomUUID(), 100);

        var lancamento = Lancamento.criar(List.of(debito, credito));

        assertNotNull(lancamento.getId());
        assertNotNull(lancamento.getCriadoEm());
    }

    @Test
    @DisplayName("Deve reconstruir lançamento que já existe no banco")
    void deveReconstruirLancamentoExistenteNoBanco() {
        var debito = Partida.debito(UUID.randomUUID(), 100);
        var credito = Partida.credito(UUID.randomUUID(), 100);

        var lancamento  = Lancamento.reconstruir(UUID.randomUUID(), Instant.now(), List.of(debito, credito), null);

        assertNotNull(lancamento.getId());
        assertNotNull(lancamento.getCriadoEm());
    }

    @Test
    @DisplayName("Deve criar estorno com partidas invertidas apontando para o original")
    void deveCriarEstornoComPartidasInvertidasApontandoParaOriginal() {
        UUID caixa = UUID.randomUUID();
        UUID receita = UUID.randomUUID();
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));

        // Act
        var estorno = original.estornar();

        //Assert
        assertEquals(original.getId(), estorno.getEstornoDe());
        assertTrue(estorno.isEstorno());
        assertNotEquals(original.getId(), estorno.getId());

        var partidaCaixa = estorno.getPartidas().stream()
                .filter(p -> p.getContaId().equals(receita))
                .findFirst().orElseThrow();

        assertEquals(TipoPartida.DEBITO, partidaCaixa.getTipoPartida());
    }

    @Test
    @DisplayName("Deve recusar estorno de um estorno")
    void deveRecusarEstornoDeUmEstorno() {
        // Arrange
        UUID caixa = UUID.randomUUID();
        UUID receita = UUID.randomUUID();
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));
        var estorno = original.estornar();

        assertThrows(EstornoNaoPermitidoException.class, estorno::estornar);
    }

    @Test
    @DisplayName("Deve reconstruir estorno preservando o original")
    void deveReconstruirEstornoPreservandoOriginal() {
        UUID idOriginal = UUID.randomUUID();
        var lancamento = Lancamento.reconstruir(UUID.randomUUID(), Instant.now(),
                List.of(Partida.debito(UUID.randomUUID(), 100), Partida.credito(UUID.randomUUID(), 100)),
                idOriginal);

        assertEquals(idOriginal, lancamento.getEstornoDe());
        assertTrue(lancamento.isEstorno());

    }

}
