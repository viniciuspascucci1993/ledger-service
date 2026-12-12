package com.viniciuspascucci.ledger.application.port.in;

import com.viniciuspascucci.ledger.domain.CursorExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;

import java.util.UUID;

public interface ConsultarExtratoUseCase {
    PaginaExtrato consultar(UUID contaId, CursorExtrato cursor, int tamanho);
}
