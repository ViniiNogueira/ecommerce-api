package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Pedido;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(Long id, Long usuarioId, String nomeUsuario, Instant dataHora,
                             StatusPedido status, FormaPagamento formaPagamento, String cep,
                             String numero, String complemento, BigDecimal total,
                             List<ItemPedidoResponse> itens) {
    public PedidoResponse {
        itens = List.copyOf(itens);
    }

    public static PedidoResponse from(Pedido pedido) {
        return new PedidoResponse(pedido.getId(), pedido.getUsuario().getId(),
                pedido.getUsuario().getNome(), pedido.getDataHora(), pedido.getStatus(),
                pedido.getFormaPagamento(), pedido.getCep(), pedido.getNumero(), pedido.getComplemento(),
                pedido.calcularTotal(), pedido.getItens().stream().map(ItemPedidoResponse::from).toList());
    }
}
