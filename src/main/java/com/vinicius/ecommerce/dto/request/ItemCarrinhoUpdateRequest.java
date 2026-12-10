package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;

public record ItemCarrinhoUpdateRequest(
        @PositiveOrZero Integer quantidade,
        Boolean selecionado) {
    @AssertTrue(message = "Informe quantidade ou selecionado")
    public boolean isUpdateValid() {
        return quantidade != null || selecionado != null;
    }
}
