package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import com.viniciuspascucci.ledger.application.idempotencia.HashRequisicao;
import com.viniciuspascucci.ledger.application.port.in.EstornarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;
import com.viniciuspascucci.ledger.application.port.out.LancamentoRepository;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.Lancamento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class EstornarLancamentoService implements EstornarLancamentoUseCase {

    private final LancamentoRepository lancamentoRepository;
    private final ChaveIdempotenciaRepository chaveIdempotenciaRepository;

    public EstornarLancamentoService(LancamentoRepository lancamentoRepository,
                                     ChaveIdempotenciaRepository chaveIdempotenciaRepository) {
        this.lancamentoRepository = lancamentoRepository;
        this.chaveIdempotenciaRepository = chaveIdempotenciaRepository;
    }

    @Override
    @Transactional
    public Lancamento estornar(UUID lancamentoId, String idempotencyKey) {

        String hash = HashRequisicao.sha256Hex("ESTORNO:" + lancamentoId);

        Optional<ChaveIdempotencia> existente = chaveIdempotenciaRepository.buscar(idempotencyKey);
        if (existente.isPresent()) {
            ChaveIdempotencia chave = existente.get();
            if (!hash.equals(chave.getHashRequisicao())) {
                throw new ChaveIdempotenciaConflitoException(idempotencyKey);
            }
            return lancamentoRepository.buscarPorId(chave.getLancamentoId()).
                    orElseThrow();
        }

        Lancamento original = lancamentoRepository.buscarPorId(lancamentoId)
                .orElseThrow(() -> new LancamentoNaoEncontradoException(lancamentoId));
        if (lancamentoRepository.existeEstornoDe(original.getId())) {
            throw new EstornoNaoPermitidoException("Lançamento ja foi estornado: " + original.getId());
        }
        Lancamento estorno = original.estornar();
        lancamentoRepository.salvar(estorno);

        chaveIdempotenciaRepository.salvar(new ChaveIdempotencia(
                idempotencyKey,
                hash,
                estorno.getId(),
                Instant.now().truncatedTo(ChronoUnit.MICROS)));

        return estorno;
    }
}
