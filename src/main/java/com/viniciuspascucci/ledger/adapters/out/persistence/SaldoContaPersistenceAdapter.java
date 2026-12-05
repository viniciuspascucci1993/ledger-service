package com.viniciuspascucci.ledger.adapters.out.persistence;

import com.viniciuspascucci.ledger.application.port.out.SaldoContaRepository;
import com.viniciuspascucci.ledger.domain.SaldoConta;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class SaldoContaPersistenceAdapter implements SaldoContaRepository {

    private final PartidaJpaRepository partidaJpaRepository;

    public SaldoContaPersistenceAdapter(PartidaJpaRepository partidaJpaRepository) {
        this.partidaJpaRepository = partidaJpaRepository;
    }

    @Override
    public SaldoConta calcularSaldo(UUID contaId) {
        var totais = partidaJpaRepository.somarPorConta(contaId);
        return new SaldoConta(
                contaId,
                totais.getTotalDebitos(),
                totais.getTotalCreditos());
    }
}
