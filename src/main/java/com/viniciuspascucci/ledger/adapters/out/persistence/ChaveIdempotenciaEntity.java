package com.viniciuspascucci.ledger.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
public class ChaveIdempotenciaEntity implements Persistable<String> {

    @Id
    @Column(name = "chave")
    private String chave;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "hash_requisicao", nullable = false, length = 64)
    private String hashRequisicao;
    private UUID lancamentoId;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected ChaveIdempotenciaEntity() {}

    public ChaveIdempotenciaEntity(String chave, String hashRequisicao, UUID lancamentoId, Instant criadoEm) {
        this.chave = chave;
        this.hashRequisicao = hashRequisicao;
        this.lancamentoId = lancamentoId;
        this.criadoEm = criadoEm;
    }

    public String getChave() {
        return chave;
    }

    public String getHashRequisicao() {
        return hashRequisicao;
    }

    public UUID getLancamentoId() {
        return lancamentoId;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    @Override
    public @Nullable String getId() {
        return chave;
    }

    @Override
    public boolean isNew() {
        return true;
    }
}
