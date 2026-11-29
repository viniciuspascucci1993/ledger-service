package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoCommand;
import com.viniciuspascucci.ledger.application.port.in.PartidaCommand;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.LancamentoDesequilibradoException;
import com.viniciuspascucci.ledger.domain.TipoPartida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CriarLancamentoServiceTest {

    private final LancamentoRepositoryEmMemoria repository = new LancamentoRepositoryEmMemoria();
    private final ChaveIdempotenciaRepositoryEmMemoria chaves = new ChaveIdempotenciaRepositoryEmMemoria();
    private final CriarLancamentoService service = new CriarLancamentoService(repository, chaves);

    private final UUID caixa = UUID.randomUUID();
    private final UUID receita = UUID.randomUUID();

    @Test
    @DisplayName("Deveria criar e salvar um lançamento equilibrado")
    void deveCriarESalvarLancamentoEquilibrado() {
        var comando = comando("chave-1", 5000, 5000);
        Lancamento criado = service.criar(comando);

        assertTrue(repository.buscarPorId(criado.getId()).isPresent());
        assertEquals(2, criado.getPartidas().size());
    }

    @Test
    @DisplayName("Não deveria salvar um lançamento desequilibrado")
    void naoDeveSalvarLancamentoDesequilibrado() {
        var comando = comando("chave-1", 5000, 4000);

        assertThrows(LancamentoDesequilibradoException.class, () -> service.criar(comando));
        assertEquals(0, repository.total());
    }

    @Test
    @DisplayName("Chave nova deveria criar o lançamento e gravar a chave")
    void chaveNovaDeveCriarLancamentoEGravarChave() {
        var comando = comando("chave-1", 5000, 5000);

        Lancamento criado = service.criar(comando);

        var chaveGravada = chaves.buscar("chave-1");
        assertTrue(chaveGravada.isPresent());
        assertEquals(criado.getId(), chaveGravada.get().getLancamentoId());
    }

    @Test
    @DisplayName("Mesma chave e mesmo corpo deveria devolver o lançamento original sem criar outro")
    void mesmaChaveMesmoCorpoDeveDevolverOriginal() {
        Lancamento primeiro = service.criar(comando("chave-1", 5000, 5000));
        Lancamento segundo = service.criar(comando("chave-1", 5000, 5000));

        assertEquals(primeiro.getId(), segundo.getId());
        assertEquals(1, repository.total());
    }

    @Test
    @DisplayName("Mesma chave e corpo diferente deveria lançar conflito sem criar outro lançamento")
    void mesmaChaveCorpoDiferenteDeveLancarConflito() {
        service.criar(comando("chave-1", 5000, 5000));

        assertThrows(ChaveIdempotenciaConflitoException.class,
                () -> service.criar(comando("chave-1", 7000, 7000)));
        assertEquals(1, repository.total());
    }

    @Test
    @DisplayName("Lançamento desequilibrado não deveria gravar a chave")
    void desequilibradoNaoDeveGravarChave() {
        assertThrows(LancamentoDesequilibradoException.class,
                () -> service.criar(comando("chave-1", 5000, 4000)));
        assertEquals(0, repository.total());
    }


    private CriarLancamentoCommand comando(String chave, long debito, long credito) {
        return new CriarLancamentoCommand(chave, List.of(
                new PartidaCommand(caixa, TipoPartida.DEBITO, debito),
                new PartidaCommand(receita, TipoPartida.CREDITO, credito)));
    }
}
