package com.viniciuspascucci.ledger.adapters.in.scheduler;

import com.viniciuspascucci.ledger.application.service.LimparChavesExpiradasService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LimpezaChavesIdempotenciaJob {

    private static final Logger log = LoggerFactory.getLogger(LimpezaChavesIdempotenciaJob.class);

    private final LimparChavesExpiradasService service;

    public LimpezaChavesIdempotenciaJob(LimparChavesExpiradasService service) {
        this.service = service;
    }

    @Scheduled(cron = "0 0 3 * * *", zone = "America/Sao_Paulo")   // todo dia às 03:00
    void executar() {
        int removidas = service.limpar();
        log.info("Limpeza de chaves de idempotência: {} removidas", removidas);
    }
}
