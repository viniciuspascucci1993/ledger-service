package com.viniciuspascucci.ledger.adapters.out.persistence;

import com.viniciuspascucci.ledger.TestcontainersConfiguration;
import com.viniciuspascucci.ledger.application.port.out.ExtratoContaRepository;
import com.viniciuspascucci.ledger.application.port.out.LancamentoRepository;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class ExtratoContaPersistenceAdapterTest {

    @Autowired
    private ExtratoContaRepository extratoContaRepository;

    @Autowired
    private LancamentoRepository lancamentoRepository;

    @Test
    @DisplayName("Conta sem partidas deveria retornar página vazia e sem próximo cursor")
    void deveRetornarPaginaVaziaQuandoContaSemMovimento() {
        UUID contaId = UUID.randomUUID();
        var pagina = extratoContaRepository.buscar(contaId, null, 3);
        assertNull(pagina.getProximoCursor());
    }

    @Test
    @DisplayName("Extrato maior que a página deveria vir em duas páginas, sem repetir nem pular")
    void deveRetornarDuasPaginasSemRepetirQuandoExtratoMaiorQueTamanho() {
        // Arrange:
        UUID caixa = UUID.randomUUID();
        UUID receita = UUID.randomUUID();
        Set<UUID> gabarito = new HashSet<>();

        for (int i = 1; i <= 7; i++) {
            var lancacamento = Lancamento.criar(List.of(
                    Partida.debito(caixa, 1000 * i),
                    Partida.credito(receita, 1000 * i)));
            lancamentoRepository.salvar(lancacamento);

            lancacamento.getPartidas().stream().filter(
                    p -> p.getContaId().equals(caixa))
                    .forEach(p -> gabarito.add(p.getId()));
        }
        // Act:
        var pagina1 = extratoContaRepository.buscar(caixa, null, 3);
        var pagina2 = extratoContaRepository.buscar(caixa, pagina1.getProximoCursor(), 3);
        var pagina3 = extratoContaRepository.buscar(caixa, pagina2.getProximoCursor(), 3);
        // Assert:

        assertEquals(3, pagina1.getItens().size());
        assertNotNull(pagina1.getProximoCursor());

        assertEquals(3, pagina2.getItens().size());
        assertNotNull(pagina2.getProximoCursor());

        assertEquals(1, pagina3.getItens().size());
        assertNull(pagina3.getProximoCursor());

        Set<UUID> vistos = new HashSet<>();
        pagina1.getItens().forEach(item -> vistos.add(item.getPartidaId()));
        pagina2.getItens().forEach(item -> vistos.add(item.getPartidaId()));
        pagina3.getItens().forEach(item -> vistos.add(item.getPartidaId()));

        assertEquals(gabarito, vistos);
    }
}
