package com.viniciuspascucci.ledger.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "lancamentos")
public class LancamentoEntity {

    @Id
    private UUID id;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "estorno_de")
    private UUID estornoDe;

    protected LancamentoEntity() { }

    public LancamentoEntity(UUID id, Instant criadoEm, UUID estornoDe) {
        this.id = id;
        this.criadoEm = criadoEm;
        this.estornoDe = estornoDe;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public UUID getEstornoDe() {
        return estornoDe;
    }
}
