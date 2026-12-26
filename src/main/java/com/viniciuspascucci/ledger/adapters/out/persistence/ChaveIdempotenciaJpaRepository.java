package com.viniciuspascucci.ledger.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface ChaveIdempotenciaJpaRepository extends JpaRepository<ChaveIdempotenciaEntity, String> {

    @Modifying
    @Query("DELETE FROM ChaveIdempotenciaEntity c WHERE c.criadoEm < :limite")
    int removerChavesCriadasAntesDe(@Param("limite") Instant limite);
}
