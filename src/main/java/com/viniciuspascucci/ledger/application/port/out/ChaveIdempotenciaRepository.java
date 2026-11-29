package com.viniciuspascucci.ledger.application.port.out;

import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;

import java.util.Optional;

public interface ChaveIdempotenciaRepository {

    Optional<ChaveIdempotencia> buscar(String chave);
    void salvar(ChaveIdempotencia chaveIdempotencia);
}
