package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FuncionarioCargoRequest(@NotNull @Positive Long cargoId) {}
