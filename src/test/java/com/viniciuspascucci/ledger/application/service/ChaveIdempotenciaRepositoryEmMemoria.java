package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;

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

    int total() {
        return chaves.size();
    }
}
