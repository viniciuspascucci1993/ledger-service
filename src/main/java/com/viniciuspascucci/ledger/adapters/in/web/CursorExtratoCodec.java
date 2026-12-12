package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.domain.CursorExtrato;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.UUID;

final class CursorExtratoCodec {

    private CursorExtratoCodec() { }

    static String codificar(CursorExtrato cursorExtrato) {
        String texto = cursorExtrato.getCriadoEm() + "|" + cursorExtrato.getId();
        byte[] bytes = texto.getBytes(StandardCharsets.UTF_8);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static CursorExtrato decodificar(String token) {
        try {
            // 1. Base64 -> bytes
            byte[] bytes = Base64.getUrlDecoder().decode(token);
            // 2. bytes -> texto
            String texto = new String(bytes, StandardCharsets.UTF_8);
            // 3. separa no "|" (lembra do "\\|")
            String[] partes = texto.split("\\|");
            // 4. primeira parte -> Instant
            Instant criadoEm = Instant.parse(partes[0]);
            // 5. segunda parte -> UUID
            UUID id = UUID.fromString(partes[1]);
            // 6. devolve o CursorExtrato (atenção à ordem do construtor: id, criadoEm)
            return new CursorExtrato(id, criadoEm);
        } catch (IllegalArgumentException | DateTimeParseException | ArrayIndexOutOfBoundsException e) {
            throw new CursorInvalidoException(token);
        }
    }
}
