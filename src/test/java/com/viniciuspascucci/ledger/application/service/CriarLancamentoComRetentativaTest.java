package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoCommand;
import com.viniciuspascucci.ledger.application.port.in.PartidaCommand;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.LancamentoDesequilibradoException;
import com.viniciuspascucci.ledger.domain.Partida;
import com.viniciuspascucci.ledger.domain.TipoPartida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class CriarLancamentoComRetentativaTest {

    private CriarLancamentoService service;
    private CriarLancamentoComRetentativa porteiro;
    private CriarLancamentoCommand comando;
    private Lancamento lancamento;

    @BeforeEach
    void setup() {
        service = mock(CriarLancamentoService.class);
        porteiro = new CriarLancamentoComRetentativa(service);

        comando = new CriarLancamentoCommand("chave-1", List.of(
                new PartidaCommand(UUID.randomUUID(), TipoPartida.DEBITO, 5000),
                new PartidaCommand(UUID.randomUUID(), TipoPartida.CREDITO, 5000)));

        lancamento = Lancamento.criar(List.of(
                Partida.debito(UUID.randomUUID(), 5000),
                Partida.credito(UUID.randomUUID(), 5000)));

    }


    @Test
    @DisplayName("Deve Tentar de novo quando chave estiver duplicada")
    void deveTentarDeNovoQuandoChaveDuplicada() {
        //Arrange
        when(service.criar(comando)).thenThrow(new DataIntegrityViolationException("chave duplicada"))
                .thenReturn(lancamento);
        //Act
        var result = porteiro.criar(comando);

        //Assert
        assertEquals(lancamento, result);
        verify(service, times(2)).criar(comando);
    }

    @Test
    @DisplayName("Deveria chamar uma vez só quando a primeira tentativa dá certo")
    void deveChamarUmaVezQuandoPrimeiraTentativaDaCerto() {
        when(service.criar(comando)).thenReturn(lancamento);
        var result = porteiro.criar(comando);
        assertEquals(lancamento, result);
        verify(service, times(1)).criar(comando);
    }

    @Test
    @DisplayName("Não deveria tentar de novo quando o erro não for de chave duplicada")
    void naoDeveTentarDeNovoQuandoErroNaoForChaveDuplicada() {
        when(service.criar(comando)).thenThrow(new LancamentoDesequilibradoException("chave duplicada"))
                .thenReturn(lancamento);
        assertThrows(LancamentoDesequilibradoException.class, () -> porteiro.criar(comando));
        verify(service, times(1)).criar(comando);

    }
}
