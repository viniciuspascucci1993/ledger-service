package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ChaveIdempotenciaRepositoryEmMemoria implements ChaveIdempotenciaRepository {

    private final Map<String, ChaveIdempotencia> chaves = new HashMap<>();

    @Override
    public Optional<ChaveIdempotencia> buscar(String chave ) {
        return Optional.ofNullable(chaves.get(chave));
    }

    @Override
    public void salvar(ChaveIdempotencia chave) {
        chaves.put(chave.getChave(), chave);
    }

    @Override
    public int removerChavesCriadasAntesDe(Instant limite) {
        int antes = chaves.size();
        chaves.values().removeIf(c -> c.getCriadoEm().isBefore(limite));
        return antes - chaves.size();
    }

    int total() {
        return chaves.size();
    }
}
