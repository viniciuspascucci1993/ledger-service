package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.port.in.ConsultarSaldoUseCase;
import com.viniciuspascucci.ledger.application.port.out.SaldoContaRepository;
import com.viniciuspascucci.ledger.domain.SaldoConta;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ConsultarSaldoService implements ConsultarSaldoUseCase {

    private final SaldoContaRepository saldoContaRepository;

    public ConsultarSaldoService(SaldoContaRepository saldoContaRepository) {
        this.saldoContaRepository = saldoContaRepository;
    }


    @Override
    public SaldoConta consultar(UUID contaId) {
        return saldoContaRepository.calcularSaldo(contaId);
    }
}
