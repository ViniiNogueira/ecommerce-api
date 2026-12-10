package com.vinicius.ecommerce.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CarrinhoTest {
    @Test
    void totalConsideraSomenteItensSelecionados() {
        Carrinho carrinho = new Carrinho();
        Produto selecionado = produto(1L, "10.50");
        Produto naoSelecionado = produto(2L, "7.00");
        carrinho.adicionar(selecionado, 2);
        carrinho.adicionar(naoSelecionado, 3);
        carrinho.getItens().get(1).setSelecionado(false);

        assertEquals(new BigDecimal("21.00"), carrinho.total());
    }

    private Produto produto(Long id, String preco) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setPreco(new BigDecimal(preco));
        return produto;
    }
}
