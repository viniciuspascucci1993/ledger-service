package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class EstornarLancamentoServiceTest {

    private final LancamentoRepositoryEmMemoria repository = new LancamentoRepositoryEmMemoria();
    private final EstornarLancamentoService service = new EstornarLancamentoService(repository);

    private final UUID caixa = UUID.randomUUID();
    private final UUID receita = UUID.randomUUID();

    @Test
    @DisplayName("Deve estornar lançamento existente")
    void deveEstornarLancamentoExistente() {
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));
        repository.salvar(original);

        var estorno = service.estornar(original.getId());

        assertEquals(original.getId(), estorno.getEstornoDe());
        assertTrue(repository.existeEstornoDe(original.getId()));
    }

    @Test
    @DisplayName("Deve lançar não encontrado quando o lançamento não existe")
    void deveLancarNaoEncontradoQuandoLancamentoNaoExiste() {
        // Arrange
        UUID idInexistente = UUID.randomUUID();

        // Act + Assert
        assertThrows(LancamentoNaoEncontradoException.class, () -> service.estornar(idInexistente));
        assertEquals(0, repository.total());
    }

    @Test
    @DisplayName("Deve recusar estorno quando o lançamento já foi estornado")
    void deveRecusarQuandoLancamentoJaFoiEstornado() {
        // Arrange: um original salvo e já estornado uma vez
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));
        repository.salvar(original);
        service.estornar(original.getId());

        // Act + Assert: o segundo estorno é recusado
        assertThrows(EstornoNaoPermitidoException.class, () -> service.estornar(original.getId()));
    }
}
