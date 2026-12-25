package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoCommand;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoUseCase;
import com.viniciuspascucci.ledger.domain.Lancamento;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class CriarLancamentoComRetentativa implements CriarLancamentoUseCase {

    private final CriarLancamentoService criarLancamentoService;

    public CriarLancamentoComRetentativa(CriarLancamentoService criarLancamentoService) {
        this.criarLancamentoService = criarLancamentoService;
    }

    @Override
    public Lancamento criar(CriarLancamentoCommand comando) {
        try {
            return criarLancamentoService.criar(comando);
        } catch (DataIntegrityViolationException ex) {
            // Outra requisição gravou a mesma chave enquanto a nossa rodava.
            // A nossa transação já fez rollback; tentando de novo, a chave existe
            // e cai no replay (ou no conflito, se o corpo for diferente).
            return criarLancamentoService.criar(comando);
        }
    }
}
