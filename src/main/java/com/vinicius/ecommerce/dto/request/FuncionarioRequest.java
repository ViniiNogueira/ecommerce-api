package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FuncionarioRequest(
        @NotNull @Positive Long usuarioId,
        @NotNull @Positive Long cargoId) {}
