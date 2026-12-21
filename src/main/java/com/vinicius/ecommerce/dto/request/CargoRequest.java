package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CargoRequest(
        @NotBlank String nome,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal salarioBase) {}
