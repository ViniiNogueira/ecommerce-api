package com.vinicius.ecommerce.dto.response;

import java.math.BigDecimal;

public record ProdutoMaisVendidoResponse(Long produtoId, String nomeProduto,
                                         Long quantidadeVendida, BigDecimal faturamentoTotal) {}
