package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.port.in.ConsultarExtratoUseCase;
import com.viniciuspascucci.ledger.application.port.out.ExtratoContaRepository;
import com.viniciuspascucci.ledger.domain.CursorExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ConsultarExtratoService implements ConsultarExtratoUseCase {

    private final ExtratoContaRepository extratoContaRepository;

    public ConsultarExtratoService(ExtratoContaRepository extratoContaRepository) {
        this.extratoContaRepository = extratoContaRepository;
    }

    @Override
    public PaginaExtrato consultar(UUID contaId, CursorExtrato cursor, int tamanho) {
        return extratoContaRepository.buscar(contaId, cursor, tamanho);
    }
}
