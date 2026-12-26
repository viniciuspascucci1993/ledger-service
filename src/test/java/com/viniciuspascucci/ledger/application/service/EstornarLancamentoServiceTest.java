package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class EstornarLancamentoServiceTest {

    private final LancamentoRepositoryEmMemoria repository = new LancamentoRepositoryEmMemoria();
    private final ChaveIdempotenciaRepositoryEmMemoria chaves = new ChaveIdempotenciaRepositoryEmMemoria();
    private final EstornarLancamentoService service = new EstornarLancamentoService(repository, chaves);

    private final UUID caixa = UUID.randomUUID();
    private final UUID receita = UUID.randomUUID();

    @Test
    @DisplayName("Deve estornar lançamento existente")
    void deveEstornarLancamentoExistente() {
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));
        repository.salvar(original);

        var estorno = service.estornar(original.getId(), "chave-1");

        assertEquals(original.getId(), estorno.getEstornoDe());
        assertTrue(repository.existeEstornoDe(original.getId()));
    }

    @Test
    @DisplayName("Deve lançar não encontrado quando o lançamento não existe")
    void deveLancarNaoEncontradoQuandoLancamentoNaoExiste() {
        // Arrange
        UUID idInexistente = UUID.randomUUID();

        // Act + Assert
        assertThrows(LancamentoNaoEncontradoException.class, () -> service.estornar(idInexistente, "chave-1"));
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
        service.estornar(original.getId(), "chave-1");

        // Act + Assert: o segundo estorno é recusado
        assertThrows(EstornoNaoPermitidoException.class, () ->
                service.estornar(original.getId(), "chave-2"));
    }

    @Test
    @DisplayName("Deveria executar replay com a mesma chave devolvendo o mesmo retorno")
    void deveriaExecutarReplayComMesmaChaveDevolveOMesmoEstorno() {
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));
        repository.salvar(original);

        String chave = "chave-estorno-1";
        var primeiro = service.estornar(original.getId(), chave);
        var segundo = service.estornar(original.getId(), chave);


        assertEquals(primeiro.getId(), segundo.getId());
        assertThat(repository.total()).isEqualTo(2);
    }

    @Test
    @DisplayName("Deveria lançar conflito ao reusar a chave para outro lançamento")
    void deveriaLancarConflitoAoReusarChaveParaOutroLancamento() {
        var original = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));

        var outro = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));

        repository.salvar(original);
        repository.salvar(outro);
        String chave = "chave-estorno-1";

        service.estornar(original.getId(), chave);

        assertThrows(ChaveIdempotenciaConflitoException.class, () ->
                service.estornar(outro.getId(), chave));

    }
}
