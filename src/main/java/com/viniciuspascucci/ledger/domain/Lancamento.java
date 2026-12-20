package com.viniciuspascucci.ledger.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class Lancamento {

    private final UUID id;
    private final Instant criadoEm;
    private final List<Partida> partidas;
    private final UUID estornoDe;

    private Lancamento(UUID id, Instant criadoEm, List<Partida> partidas, UUID estornoDe) {
        this.id = id;
        this.criadoEm = criadoEm;
        this.partidas = List.copyOf(partidas);
        this.estornoDe = estornoDe;
    }

    public static Lancamento criar(List<Partida> partidas) {
        if (partidas.size() < 2) {
            throw new LancamentoDesequilibradoException(
                    "Lançamento precisa de pelo menos 2 partidas, recebidas: " + partidas.size());
        }

        long totalDebitos = partidas.stream()
                .filter(p -> p.getTipoPartida() == TipoPartida.DEBITO)
                .mapToLong(Partida::getValorEmCentavos)
                .sum();

        long totalCreditos = partidas.stream()
                .filter(p -> p.getTipoPartida() == TipoPartida.CREDITO)
                .mapToLong(Partida::getValorEmCentavos)
                .sum();

        if (totalDebitos != totalCreditos) {
            throw new LancamentoDesequilibradoException(
                    "Debitos (" + totalDebitos + ") diferentes de creditos (" + totalCreditos + ")");
        }


        return new Lancamento(UUID.randomUUID(), Instant.now().truncatedTo(ChronoUnit.MICROS), partidas, null);
    }

    // Recria um lançamento que JÁ EXISTE no banco
    public static Lancamento reconstruir(UUID id, Instant criadoEm, List<Partida> partidas, UUID estornoDe) {
        return new Lancamento(id, criadoEm, partidas, estornoDe);
    }

    public boolean isEstorno() {
        return estornoDe != null;
    }

    public Lancamento estornar() {
        if (isEstorno()) {
            throw new EstornoNaoPermitidoException("Um estorno não pode ser estornado: " + id);
        }
        List<Partida> invertidas = partidas.stream().map(Partida::inverter).toList();
        return new Lancamento(UUID.randomUUID(),
                Instant.now().truncatedTo(ChronoUnit.MICROS),
                invertidas,
                this.id);
    }


    public UUID getId() {
        return id;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public List<Partida> getPartidas() {
        return partidas;
    }

    public UUID getEstornoDe() {
        return estornoDe;
    }
}
