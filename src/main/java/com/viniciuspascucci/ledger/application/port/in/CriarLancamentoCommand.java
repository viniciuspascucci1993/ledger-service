package com.viniciuspascucci.ledger.application.port.in;

import java.util.List;

public class CriarLancamentoCommand {

    private final String idempotencyKey;
    private final List<PartidaCommand> partidaCommands;

    public CriarLancamentoCommand(String idempotencyKey, List<PartidaCommand> partidaCommands) {
        this.idempotencyKey = idempotencyKey;
        this.partidaCommands = List.copyOf(partidaCommands);
    }

    public List<PartidaCommand> getPartidas() {
        return partidaCommands;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
