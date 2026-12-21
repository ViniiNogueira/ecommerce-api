package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Pedido;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(Long id, Long usuarioId, String nomeUsuario, Instant dataHora,
                             StatusPedido status, FormaPagamento formaPagamento, String cep,
                             String nomeDestinatario, String logradouro, String numero, String complemento,
                             String bairro, String cidade, String uf, Long entregadorId, String entregadorNome,
                             BigDecimal total,
                             List<ItemPedidoResponse> itens) {
    public PedidoResponse {
        itens = List.copyOf(itens);
    }

    public static PedidoResponse from(Pedido pedido) {
        return new PedidoResponse(pedido.getId(), pedido.getUsuario().getId(),
                pedido.getUsuario().getNome(), pedido.getDataHora(), pedido.getStatus(),
                pedido.getFormaPagamento(), pedido.getCep(), pedido.getNomeDestinatario(),
                pedido.getLogradouro(), pedido.getNumero(), pedido.getComplemento(), pedido.getBairro(),
                pedido.getCidade(), pedido.getUf(),
                pedido.getEntregador() == null ? null : pedido.getEntregador().getId(),
                pedido.getEntregador() == null ? null : pedido.getEntregador().getUsuario().getNome(),
                pedido.calcularTotal(), pedido.getItens().stream().map(ItemPedidoResponse::from).toList());
    }
}
