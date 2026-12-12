package com.viniciuspascucci.ledger.adapters.out.persistence;

import com.viniciuspascucci.ledger.application.port.out.ExtratoContaRepository;
import com.viniciuspascucci.ledger.domain.CursorExtrato;
import com.viniciuspascucci.ledger.domain.ItemExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class ExtratoContaPersistenceAdapter implements ExtratoContaRepository {

    private final PartidaJpaRepository jpaRepository;

    ExtratoContaPersistenceAdapter(PartidaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PaginaExtrato buscar(UUID contaId, CursorExtrato cursor, int tamanho) {

        var partidas = cursor == null
                ? jpaRepository.buscarPrimeiraPaginaDoExtrato(contaId, tamanho + 1)
                : jpaRepository.buscarPaginaDoExtratoAposCursor(contaId, tamanho + 1,
                cursor.getCriadoEm(), cursor.getId());

        boolean temMais = partidas.size() > tamanho;
        var daPagina = temMais ? partidas.subList(0, tamanho) : partidas;

        var itensPagina = daPagina.stream().map(
                p -> new ItemExtrato(p.getId(), p.getLancamentoId(), p.getTipo(),
                        p.getValorEmCentavos(), p.getCriadoEm())).toList();

        CursorExtrato proximo = null;
        if (temMais) {
            var ultima = daPagina.get(daPagina.size() - 1);
            proximo = new CursorExtrato(ultima.getId(), ultima.getCriadoEm());
        }

        return new PaginaExtrato(
                itensPagina, proximo);

    }
}
