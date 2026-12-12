package com.viniciuspascucci.ledger.application.port.out;

import com.viniciuspascucci.ledger.domain.CursorExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;

import java.util.UUID;

public interface ExtratoContaRepository {

    PaginaExtrato buscar(UUID contaId, CursorExtrato cursor, int tamanho);
}
