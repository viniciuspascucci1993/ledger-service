package com.viniciuspascucci.ledger.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChaveIdempotenciaJpaRepository extends JpaRepository<ChaveIdempotenciaEntity, String> {
}
