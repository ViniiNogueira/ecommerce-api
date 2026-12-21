package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record CargoUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "não pode ser vazio") String nome,
        @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal salarioBase) {
    @AssertTrue(message = "Informe ao menos um campo para atualizar")
    public boolean isUpdateValid() { return nome != null || salarioBase != null; }
}
