package com.viniciuspascucci.ledger.application.service;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.idempotencia.ChaveIdempotencia;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoCommand;
import com.viniciuspascucci.ledger.application.port.in.CriarLancamentoUseCase;
import com.viniciuspascucci.ledger.application.port.in.PartidaCommand;
import com.viniciuspascucci.ledger.application.port.out.ChaveIdempotenciaRepository;
import com.viniciuspascucci.ledger.application.port.out.LancamentoRepository;
import com.viniciuspascucci.ledger.domain.Lancamento;
import com.viniciuspascucci.ledger.domain.Partida;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CriarLancamentoService implements CriarLancamentoUseCase {

    private final LancamentoRepository lancamentoRepository;
    private final ChaveIdempotenciaRepository chaveIdempotenciaRepository;

    public CriarLancamentoService(LancamentoRepository lancamentoRepository, ChaveIdempotenciaRepository chaveIdempotenciaRepository) {
        this.lancamentoRepository = lancamentoRepository;
        this.chaveIdempotenciaRepository = chaveIdempotenciaRepository;
    }

    @Override
    @Transactional
    public Lancamento criar(CriarLancamentoCommand comando) {

        String hash = calcularHash(comando);

        Optional<ChaveIdempotencia> existente =
                chaveIdempotenciaRepository.buscar(comando.getIdempotencyKey());

        if (existente.isPresent()) {
            ChaveIdempotencia chave = existente.get();
            if (!hash.equals(chave.getHashRequisicao())) {
                throw new ChaveIdempotenciaConflitoException(comando.getIdempotencyKey());
            }

            return lancamentoRepository.buscarPorId(chave.getLancamentoId()).orElseThrow();
        }

        List<Partida> partidas = comando.getPartidas().stream()
                .map(this::toPartida)
                .toList();

        Lancamento lancamento = Lancamento.criar(partidas);
        lancamentoRepository.salvar(lancamento);
        chaveIdempotenciaRepository.salvar(novaChave(comando, hash, lancamento));
        return lancamento;

    }

    private ChaveIdempotencia novaChave(CriarLancamentoCommand comando, String hash, Lancamento lancamento) {
        return new ChaveIdempotencia(
                comando.getIdempotencyKey(),
                hash,
                lancamento.getId(),
                Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    private String calcularHash(CriarLancamentoCommand comando) {
        String conteudo = comando.getPartidas().stream()
                .map(p -> p.getContaId() + "|" + p.getTipo() + "|" + p.getValorEmCentavos())
                .collect(Collectors.joining(";"));

        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(conteudo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 indisponível", ex);
        }
    }

    private Partida toPartida(PartidaCommand command) {
        return switch (command.getTipo()) {
            case DEBITO -> Partida.debito(command.getContaId(), command.getValorEmCentavos());
            case CREDITO  -> Partida.credito(command.getContaId(), command.getValorEmCentavos());
        };
    }
}
