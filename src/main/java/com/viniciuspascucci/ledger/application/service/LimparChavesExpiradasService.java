package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class LimparChavesExpiradasService {

    private static final Duration VALIDADE = Duration.ofHours(24);

    private final ChaveIdempotenciaRepository chaveIdempotenciaRepository;
    private final Clock clocks;

    public LimparChavesExpiradasService(ChaveIdempotenciaRepository chaveIdempotenciaRepository, Clock clocks) {
        this.chaveIdempotenciaRepository = chaveIdempotenciaRepository;
        this.clocks = clocks;
    }

    @Transactional
    public int limpar() {
        Instant limite = Instant.now(clocks).minus(VALIDADE);
        return chaveIdempotenciaRepository.removerChavesCriadasAntesDe(limite);
    }
}
