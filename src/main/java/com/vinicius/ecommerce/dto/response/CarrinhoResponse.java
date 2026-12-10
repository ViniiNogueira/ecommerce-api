package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Carrinho;
import java.math.BigDecimal;
import java.util.List;

public record CarrinhoResponse(Long usuarioId, List<ItemCarrinhoResponse> itens, BigDecimal total) {
    public CarrinhoResponse {
        itens = List.copyOf(itens);
    }

    public static CarrinhoResponse vazio(Long usuarioId) {
        return new CarrinhoResponse(usuarioId, List.of(), BigDecimal.ZERO);
    }

    public static CarrinhoResponse from(Long usuarioId, Carrinho carrinho) {
        return new CarrinhoResponse(usuarioId,
                carrinho.getItens().stream().map(ItemCarrinhoResponse::from).toList(), carrinho.total());
    }
}
