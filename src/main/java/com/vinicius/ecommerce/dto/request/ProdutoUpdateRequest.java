package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
public record ProdutoUpdateRequest(
        String nome,
        String descricao,
        @Positive BigDecimal preco,
        @PositiveOrZero Integer estoque,
        Long categoriaId,
        Boolean ativo) {}
