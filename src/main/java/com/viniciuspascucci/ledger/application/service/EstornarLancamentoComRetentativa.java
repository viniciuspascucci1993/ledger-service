package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.port.in.EstornarLancamentoUseCase;
import com.viniciuspascucci.ledger.domain.Lancamento;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EstornarLancamentoComRetentativa implements EstornarLancamentoUseCase {

    private final EstornarLancamentoService estornarLancamentoService;

    public EstornarLancamentoComRetentativa(EstornarLancamentoService estornarLancamentoService) {
        this.estornarLancamentoService = estornarLancamentoService;
    }

    @Override
    public Lancamento estornar(UUID lancamentoId, String idempotencyKey) {
        try {
            return estornarLancamentoService.estornar(lancamentoId, idempotencyKey);
        } catch (DataIntegrityViolationException ex) {
            // Outra requisição gravou a mesma chave (ou outro estorno do mesmo lançamento)
            // enquanto a nossa rodava. Nossa transação já fez rollback; na segunda tentativa
            // a chave existe e cai no replay (ou o existeEstornoDe dá 422).
            return estornarLancamentoService.estornar(lancamentoId, idempotencyKey);
        }
    }
}
