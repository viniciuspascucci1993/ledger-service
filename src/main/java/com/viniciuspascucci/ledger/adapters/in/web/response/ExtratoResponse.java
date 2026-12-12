package com.viniciuspascucci.ledger.adapters.in.web.response;

import com.viniciuspascucci.ledger.domain.ItemExtrato;
import com.viniciuspascucci.ledger.domain.PaginaExtrato;

import java.util.List;

public record ExtratoResponse(List<ItemExtratoResponse> itens, String proximoCursor) {
    public static ExtratoResponse from(PaginaExtrato pagina, String proximoCursor) {
       return new ExtratoResponse(
               pagina.getItens().stream()
                       .map(ItemExtratoResponse::from)
                       .toList(),
               proximoCursor);
    }
}
