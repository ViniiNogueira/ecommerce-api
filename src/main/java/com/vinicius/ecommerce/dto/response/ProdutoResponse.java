package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Produto;
import java.math.BigDecimal;

public record ProdutoResponse(Long id, String nome, String descricao, BigDecimal preco,
                              int estoque, boolean ativo, Long categoriaId, String categoriaNome) {
    public static ProdutoResponse from(Produto produto) {
        return new ProdutoResponse(produto.getId(), produto.getNome(), produto.getDescricao(),
                produto.getPreco(), produto.getEstoque(), produto.isAtivo(),
                produto.getCategoria().getId(), produto.getCategoria().getNome());
    }
}
