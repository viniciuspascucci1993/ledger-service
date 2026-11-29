package com.viniciuspascucci.ledger;

import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoCommand;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.PartidaCommand;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.TipoPartida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class IdempotenciaConcorrenciaTest {

    @Autowired
    private CriarLancamentoUseCase criarLancamento;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @RepeatedTest(10)
    @DisplayName("Requisições simultâneas com a mesma chave deveriam criar um único lançamento")
    void requisicoesSimultaneasDeveriamCriarUmUnicoLancamento() throws Exception {
        // Arrange: contas novas, só deste teste, para contar as partidas depois
        UUID caixa = UUID.randomUUID();
        UUID receita = UUID.randomUUID();
        var comando = new CriarLancamentoCommand("chave-" + UUID.randomUUID(), List.of(
                new PartidaCommand(caixa, TipoPartida.DEBITO, 5000),
                new PartidaCommand(receita, TipoPartida.CREDITO, 5000)));

        int requisicoes = 10;
        ExecutorService executor = Executors.newFixedThreadPool(requisicoes);
        CountDownLatch largada = new CountDownLatch(1);

        List<Future<Lancamento>> resultados = new ArrayList<>();
        for (int i = 0; i < requisicoes; i++) {
            resultados.add(executor.submit(() -> {
                largada.await();
                return criarLancamento.criar(comando);
            }));
        }

        // Act: ...e são liberadas ao mesmo tempo
        largada.countDown();

        // Assert: todas receberam o MESMO lançamento
        UUID primeiroId = resultados.get(0).get(10, TimeUnit.SECONDS).getId();
        for (Future<Lancamento> resultado : resultados) {
            assertEquals(primeiroId, resultado.get(10, TimeUnit.SECONDS).getId());
        }

        // Assert: e só existe UM lançamento no banco
        Integer partidasDoCaixa = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM partidas WHERE conta_id = ?", Integer.class, caixa);
        assertEquals(1, partidasDoCaixa);

        executor.shutdown();
    }
}
