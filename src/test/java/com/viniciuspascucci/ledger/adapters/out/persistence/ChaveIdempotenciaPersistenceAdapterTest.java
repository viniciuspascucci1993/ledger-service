package com.viniciuspascucci.ledger.adapters.out.persistence;

import com.viniciuspascucci.ledger.TestcontainersConfiguration;
import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;
import com.viniciuspascucci.ledger.application.port.out.LancamentoRepository;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class ChaveIdempotenciaPersistenceAdapterTest {

    @Autowired
    private ChaveIdempotenciaRepository chaveIdempotenciaRepository;

    @Autowired
    private LancamentoRepository lancamentoRepository;

    @Test
    @DisplayName("Deve Salvar e Recuperar chave")
    void deveSalvarERecuperarChave() {
        //Arrange
        var lancamento = Lancamento.criar(List.of(
                Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));

        lancamentoRepository.salvar(lancamento);

        var chave = new ChaveIdempotencia(
                "chave-" + UUID.randomUUID(),
                "a".repeat(64),
                lancamento.getId(),
                Instant.now().truncatedTo(ChronoUnit.MICROS));
        //Act
        chaveIdempotenciaRepository.salvar(chave);
        var encontrada = chaveIdempotenciaRepository.buscar(chave.getChave());
        //Assert
        assertTrue(encontrada.isPresent());
        assertEquals(chave.getChave(), encontrada.get().getChave());
        assertEquals(chave.getLancamentoId(), encontrada.get().getLancamentoId());
        assertEquals(chave.getHashRequisicao(), encontrada.get().getHashRequisicao());
        assertEquals(chave.getCriadoEm(), encontrada.get().getCriadoEm());
    }

    @Test
    @DisplayName("Deveria retornar vazio quando chave nao existir")
    void deveRetornarVazioQuandoChaveNaoExiste() {
        //Arrange
        String chaveInexistente = "chave-" + UUID.randomUUID();
        //Act
        var empty = chaveIdempotenciaRepository.buscar(chaveInexistente);
        //Assert
        assertTrue(empty.isEmpty());
    }

    @Test
    @DisplayName("Deveria falhar ao tentar salvar chave duplicada")
    void deveFalharAoSalvarChaveDuplicada() {
        //Arrange
        var lancamento = Lancamento.criar(List.of(
                Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));

        lancamentoRepository.salvar(lancamento);

        var chave = new ChaveIdempotencia(
                "chave-" + UUID.randomUUID(),
                "a".repeat(64),
                lancamento.getId(),
                Instant.now().truncatedTo(ChronoUnit.MICROS));

        //Act
        chaveIdempotenciaRepository.salvar(chave);
        //Assert
        assertThrows(DataIntegrityViolationException.class, () ->
                chaveIdempotenciaRepository.salvar(chave));

        var original = chaveIdempotenciaRepository.buscar(chave.getChave());
        assertEquals(lancamento.getId(), original.get().getLancamentoId());

    }
}
