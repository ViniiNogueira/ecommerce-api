package com.vinicius.ecommerce.dto.request;

import com.vinicius.ecommerce.entity.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record StatusPedidoUpdateRequest(@NotNull StatusPedido status) {}
