package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.ItemCarrinho;
import java.math.BigDecimal;

public record ItemCarrinhoResponse(Long produtoId, String nome, BigDecimal precoUnitario,
                                   int quantidade, boolean selecionado, BigDecimal subtotal,
                                   boolean disponivel) {
    public static ItemCarrinhoResponse from(ItemCarrinho item) {
        BigDecimal preco = item.getProduto().getPreco();
        return new ItemCarrinhoResponse(item.getProduto().getId(), item.getProduto().getNome(), preco,
                item.getQuantidade(), item.isSelecionado(), preco.multiply(BigDecimal.valueOf(item.getQuantidade())),
                item.getProduto().isAtivo());
    }
}
