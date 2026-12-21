package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Pedido;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.Instant;

public record PedidoResumoResponse(Long id, Long usuarioId, String nomeUsuario, Instant dataHora,
                                   StatusPedido status, FormaPagamento formaPagamento,
                                   Long entregadorId, String entregadorNome, BigDecimal total) {
    public static PedidoResumoResponse from(Pedido pedido) {
        return new PedidoResumoResponse(pedido.getId(), pedido.getUsuario().getId(),
                pedido.getUsuario().getNome(), pedido.getDataHora(), pedido.getStatus(),
                pedido.getFormaPagamento(), pedido.getEntregador() == null ? null : pedido.getEntregador().getId(),
                pedido.getEntregador() == null ? null : pedido.getEntregador().getUsuario().getNome(),
                pedido.calcularTotal());
    }
}
