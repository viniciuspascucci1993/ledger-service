package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LimparChavesExpiradasServiceTest {

    private final ChaveIdempotenciaRepositoryEmMemoria chaves = new ChaveIdempotenciaRepositoryEmMemoria();
    private final Instant agora = Instant.parse("2026-12-25T12:00:00Z");
    private final LimparChavesExpiradasService service =
            new LimparChavesExpiradasService(chaves, Clock.fixed(agora, ZoneOffset.UTC));

    @Test
    @DisplayName("Deveria remover somente chaves com mais de 24 horas")
    void deveriaRemoverSomenteChavesComMaisDe24Horas() {
        chaves.salvar(new ChaveIdempotencia("velha", "hash", UUID.randomUUID(),
                agora.minus(Duration.ofHours(25))));
        chaves.salvar(new ChaveIdempotencia("nova",  "hash", UUID.randomUUID(),
                agora.minus(Duration.ofHours(1))));

        int chavesRemovidas = service.limpar();

        assertEquals(1, chavesRemovidas);
        assertEquals(1, chaves.total());
    }
}
