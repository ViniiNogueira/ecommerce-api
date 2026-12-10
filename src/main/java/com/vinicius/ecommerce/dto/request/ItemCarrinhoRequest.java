package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemCarrinhoRequest(
        @NotNull @Positive Long produtoId,
        @NotNull @Positive Integer quantidade) {}
