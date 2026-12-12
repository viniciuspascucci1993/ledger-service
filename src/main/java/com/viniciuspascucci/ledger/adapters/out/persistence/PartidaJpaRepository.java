package com.viniciuspascucci.ledger.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

interface PartidaJpaRepository extends JpaRepository<PartidaEntity, UUID> {
    List<PartidaEntity> findByLancamentoId(UUID lancamentoId);

    @Query(value = """
            SELECT
              CAST(COALESCE(SUM(CASE WHEN tipo = 'DEBITO'  THEN valor_em_centavos END), 0) AS BIGINT) AS "totalDebitos",
              CAST(COALESCE(SUM(CASE WHEN tipo = 'CREDITO' THEN valor_em_centavos END), 0) AS BIGINT) AS "totalCreditos"
            FROM partidas
            WHERE conta_id = :contaId
            """, nativeQuery = true)
    TotaisPorConta somarPorConta(@Param("contaId") UUID contaId);

    @Query(value = """
            SELECT * FROM partidas
            WHERE conta_id = :contaId
            ORDER BY criado_em DESC, id DESC
            LIMIT :limite
            """, nativeQuery = true)
    List<PartidaEntity> buscarPrimeiraPaginaDoExtrato(@Param("contaId") UUID contaId,
                                                         @Param("limite") int limite);

    @Query(value = """
            SELECT * FROM partidas
            WHERE conta_id = :contaId
                AND (criado_em, id) < (:cursorCriadoEm, :cursorId)
            ORDER BY criado_em DESC, id DESC
            LIMIT :limite
            """, nativeQuery = true)
    List<PartidaEntity> buscarPaginaDoExtratoAposCursor(@Param("contaId") UUID contaId,
                                                      @Param("limite") int limite,
                                                      @Param("cursorCriadoEm") Instant cursorCriadoEm,
                                                      @Param("cursorId") UUID cursorId);

    interface TotaisPorConta {
        Long getTotalDebitos();
        Long getTotalCreditos();
    }
}
