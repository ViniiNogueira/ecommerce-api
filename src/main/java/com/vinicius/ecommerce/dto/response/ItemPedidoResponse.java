package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.ItemPedido;
import java.math.BigDecimal;

public record ItemPedidoResponse(Long produtoId, String nomeProduto, int quantidade,
                                 BigDecimal precoUnitario, BigDecimal subtotal) {
    public static ItemPedidoResponse from(ItemPedido item) {
        return new ItemPedidoResponse(item.getProduto().getId(), item.getProduto().getNome(),
                item.getQuantidade(), item.getPrecoUnitario(), item.calcularSubtotal());
    }
}
