package com.vinicius.ecommerce.dto.request;

import com.vinicius.ecommerce.entity.FormaPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PedidoRequest(
        @NotNull FormaPagamento formaPagamento,
        @NotBlank String cep,
        @NotBlank String numero,
        String complemento) {}
