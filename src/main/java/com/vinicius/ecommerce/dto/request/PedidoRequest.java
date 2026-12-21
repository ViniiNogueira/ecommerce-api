package com.vinicius.ecommerce.dto.request;

import com.vinicius.ecommerce.entity.FormaPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequest(
        @NotNull FormaPagamento formaPagamento,
        @NotNull @Positive Long enderecoId) {}
