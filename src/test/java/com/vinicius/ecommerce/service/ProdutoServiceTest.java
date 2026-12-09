package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.dto.request.ProdutoRequest;
import com.vinicius.ecommerce.dto.request.ProdutoUpdateRequest;
import com.vinicius.ecommerce.entity.Categoria;
import com.vinicius.ecommerce.entity.Produto;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CategoriaRepository;
import com.vinicius.ecommerce.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {
    @Mock private ProdutoRepository produtoRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @InjectMocks private ProdutoService produtoService;

    @Test
    void criaProduto() {
        Categoria categoria = categoria();
        ProdutoRequest request = request();
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto produto = invocation.getArgument(0);
            produto.setId(10L);
            return produto;
        });

        Produto produto = produtoService.criar(request);

        assertSame(categoria, produto.getCategoria());
        assertTrue(produto.isAtivo());
        assertSame(10L, produto.getId());
    }

    @Test
    void buscarIdInexistenteRetorna404() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> produtoService.buscar(99L));
    }

    @Test
    void desativaProduto() {
        Produto produto = new Produto();
        produto.setAtivo(true);
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));

        produtoService.desativar(2L);

        assertFalse(produto.isAtivo());
        verify(produtoRepository).save(produto);
    }

    @Test
    void patchAtualizaApenasCampoEnviado() {
        Produto produto = produto(true);
        produto.setNome("Nome antigo");
        produto.setDescricao("Descrição antiga");
        produto.setPreco(new BigDecimal("20.00"));
        produto.setEstoque(3);
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        var response = produtoService.atualizarParcial(2L,
                new ProdutoUpdateRequest("Novo nome", "   ", null, null, null, null));

        assertEquals("Novo nome", response.nome());
        assertEquals("Descrição antiga", response.descricao());
        assertEquals(new BigDecimal("20.00"), response.preco());
        assertEquals(3, response.estoque());
        assertTrue(response.ativo());
        verify(produtoRepository).save(produto);
    }

    @Test
    void patchDesativaProdutoComAtivoFalse() {
        Produto produto = produto(true);
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        var response = produtoService.atualizarParcial(2L,
                new ProdutoUpdateRequest(null, null, null, null, null, false));

        assertFalse(response.ativo());
        verify(produtoRepository).save(produto);
    }

    @Test
    void patchReativaProdutoInativoComAtivoTrue() {
        Produto produto = produto(false);
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        var response = produtoService.atualizarParcial(2L,
                new ProdutoUpdateRequest(null, null, null, null, null, true));

        assertTrue(response.ativo());
        verify(produtoRepository).save(produto);
    }

    @Test
    void patchComAtivoNuloMantemSituacaoAtual() {
        Produto produto = produto(false);
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        var response = produtoService.atualizarParcial(2L,
                new ProdutoUpdateRequest(null, null, null, null, null, null));

        assertFalse(response.ativo());
        verify(produtoRepository).save(produto);
    }

    @Test
    void patchComCamposVaziosMantemDadosOriginais() {
        Produto produto = produto(true);
        produto.setNome("Nome original");
        produto.setDescricao("Descrição original");
        produto.setPreco(new BigDecimal("15.00"));
        produto.setEstoque(8);
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        var response = produtoService.atualizarParcial(2L,
                new ProdutoUpdateRequest("  ", "", null, null, null, null));

        assertEquals("Nome original", response.nome());
        assertEquals("Descrição original", response.descricao());
        assertEquals(new BigDecimal("15.00"), response.preco());
        assertEquals(8, response.estoque());
        assertTrue(response.ativo());
        verify(produtoRepository).save(produto);
    }

    @Test
    void patchIdInexistenteLanca404() {
        when(produtoRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> produtoService.atualizarParcial(404L,
                new ProdutoUpdateRequest("Nome", null, null, null, null, null)));
    }

    private Produto produto(boolean ativo) {
        Produto produto = new Produto();
        produto.setId(2L);
        produto.setAtivo(ativo);
        produto.setCategoria(categoria());
        return produto;
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Livros");
        return categoria;
    }

    private ProdutoRequest request() {
        return new ProdutoRequest("Livro", null, new BigDecimal("20.00"), 3, 1L);
    }
}
