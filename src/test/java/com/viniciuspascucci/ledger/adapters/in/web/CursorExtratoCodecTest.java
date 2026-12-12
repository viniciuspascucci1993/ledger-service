package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.domain.CursorExtrato;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CursorExtratoCodecTest {

    @Test
    @DisplayName("Deve Recuperar o mesmo cursor quando codificar e decodificar")
    void deveRecuperarOMesmoCursorQuandoCodificarEDecodificar() {
        // Arrange
        UUID id = UUID.randomUUID();
        Instant data = Instant.parse("2026-12-12T10:00:00.123456Z");
        var original = new CursorExtrato(id, data);

        //Act
        String token = CursorExtratoCodec.codificar(original);
        CursorExtrato recuperado = CursorExtratoCodec.decodificar(token);

        //Assert
        assertEquals(id, recuperado.getId());
        assertEquals(data, recuperado.getCriadoEm());
    }

    @Test
    @DisplayName("Deve Lançar Cursor inválido quando token não for em Base64")
    void deveLancarCursorInvalidoQuandoTokenNaoForBase64() {
        assertThrows(CursorInvalidoException.class, () -> CursorExtratoCodec.decodificar("abc!!!"));
    }

    @Test
    @DisplayName("Deve Lançar Cursor inválido quando token não tiver separador")
    void deveLancarCursorInvalidoQuandoTokenNaoTiverSeparador() {
        String tokenSemSeparador = Base64.getUrlEncoder().encodeToString("semseparador".getBytes());
        assertThrows(CursorInvalidoException.class, () -> CursorExtratoCodec.decodificar(tokenSemSeparador));

    }

}
