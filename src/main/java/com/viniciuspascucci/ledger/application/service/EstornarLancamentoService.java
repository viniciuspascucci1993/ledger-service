package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.application.port.in.EstornarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.out.LancamentoRepository;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.Lancamento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class EstornarLancamentoService implements EstornarLancamentoUseCase {

    private final LancamentoRepository lancamentoRepository;

    public EstornarLancamentoService(LancamentoRepository lancamentoRepository) {
        this.lancamentoRepository = lancamentoRepository;
    }

    @Override
    @Transactional
    public Lancamento estornar(UUID lancamentoId) {
        Lancamento original = lancamentoRepository.buscarPorId(lancamentoId)
                .orElseThrow(() -> new LancamentoNaoEncontradoException(lancamentoId));
        if (lancamentoRepository.existeEstornoDe(original.getId())) {
            throw new EstornoNaoPermitidoException("Lançamento ja foi estornado: " + original.getId());
        }
        Lancamento estorno = original.estornar();
        lancamentoRepository.salvar(estorno);
        return estorno;
    }
}
