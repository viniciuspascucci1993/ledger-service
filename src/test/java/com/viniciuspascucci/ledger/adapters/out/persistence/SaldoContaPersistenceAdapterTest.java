package com.viniciuspascucci.ledger.adapters.out.persistence;

import com.viniciuspascucci.ledger.TestcontainersConfiguration;
import com.viniciuspascucci.ledger.application.port.out.LancamentoRepository;
import com.viniciuspascucci.ledger.application.port.out.SaldoContaRepository;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class SaldoContaPersistenceAdapterTest {

    @Autowired
    private SaldoContaRepository saldoContaRepository;

    @Autowired
    private LancamentoRepository lancamentoRepository;

    @Test
    @DisplayName("Deve somar debitos e creditos da conta")
    void deveSomarDebitosECreditosDaConta() {
        UUID caixa = UUID.randomUUID();
        UUID receita = UUID.randomUUID();
        UUID fornecedor = UUID.randomUUID();

        var venda = Lancamento.criar(List.of(
                Partida.debito(caixa, 5000),
                Partida.credito(receita, 5000)));

        var outraVenda = Lancamento.criar(List.of(
                Partida.debito(caixa, 2000),
                Partida.credito(receita, 2000)));
        var pagamento = Lancamento.criar(List.of(
                Partida.debito(fornecedor, 3000),
                Partida.credito(caixa, 3000)));

        lancamentoRepository.salvar(venda);
        lancamentoRepository.salvar(outraVenda);
        lancamentoRepository.salvar(pagamento);

        var saldo = saldoContaRepository.calcularSaldo(caixa);

        assertEquals(caixa, saldo.getContaId());
        assertEquals(7000, saldo.getTotalDebitosEmCentavos());
        assertEquals(3000, saldo.getTotalCreditosEmCentavos());
        assertEquals(4000, saldo.getSaldoEmCentavos());
    }

    @Test
    @DisplayName("Deve retornar zero para conta sem movimento")
    void deveRetornarZeroParaContaSemMovimento() {
        UUID contaZerada = UUID.randomUUID();
        var saldo = saldoContaRepository.calcularSaldo(contaZerada);

        assertEquals(contaZerada, saldo.getContaId());
        assertEquals(0, saldo.getTotalDebitosEmCentavos());
        assertEquals(0, saldo.getTotalCreditosEmCentavos());
        assertEquals(0, saldo.getSaldoEmCentavos());
    }
}
