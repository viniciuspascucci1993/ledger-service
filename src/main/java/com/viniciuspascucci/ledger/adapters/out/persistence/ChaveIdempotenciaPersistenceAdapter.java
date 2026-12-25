package com.viniciuspascucci.ledger.adapters.out.persistence;

import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
class ChaveIdempotenciaPersistenceAdapter implements ChaveIdempotenciaRepository {

    private final ChaveIdempotenciaJpaRepository jpaRepository;

    ChaveIdempotenciaPersistenceAdapter(ChaveIdempotenciaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ChaveIdempotencia> buscar(String chave) {
        return jpaRepository.findById(chave)
                .map(entity -> new ChaveIdempotencia(entity.getChave(), entity.getHashRequisicao(),
                        entity.getLancamentoId(), entity.getCriadoEm()));
    }

    @Override
    public void salvar(ChaveIdempotencia chave) {
        jpaRepository.save(new ChaveIdempotenciaEntity(
                chave.getChave(),
                chave.getHashRequisicao(),
                chave.getLancamentoId(),
                chave.getCriadoEm()));
    }

    @Override
    public int removerChavesCriadasAntesDe(Instant limite) {
        return jpaRepository.removerChavesCriadasAntesDe(limite);
    }
}
