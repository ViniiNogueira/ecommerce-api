package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.dto.request.ItemCarrinhoRequest;
import com.vinicius.ecommerce.dto.request.ItemCarrinhoUpdateRequest;
import com.vinicius.ecommerce.entity.Carrinho;
import com.vinicius.ecommerce.entity.ItemCarrinho;
import com.vinicius.ecommerce.entity.Produto;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CarrinhoRepository;
import com.vinicius.ecommerce.repository.ProdutoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CarrinhoServiceTest {
    @Mock private CarrinhoRepository carrinhoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ProdutoRepository produtoRepository;
    @InjectMocks private CarrinhoService carrinhoService;

    @Test
    void adicionaItemNovo() {
        Usuario usuario = usuario(true);
        Produto produto = produto(10L, true, 5);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(produto));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.empty());
        when(carrinhoRepository.save(any(Carrinho.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = carrinhoService.adicionarItem(1L, new ItemCarrinhoRequest(10L, 2));

        assertEquals(1, response.itens().size());
        assertEquals(2, response.itens().getFirst().quantidade());
        assertEquals(new BigDecimal("20.00"), response.total());
    }

    @Test
    void adicionaSomandoQuantidadeDoItemExistente() {
        Usuario usuario = usuario(true);
        Produto produto = produto(10L, true, 8);
        Carrinho carrinho = carrinho(usuario);
        carrinho.adicionar(produto, 2);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(produto));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));
        when(carrinhoRepository.save(carrinho)).thenReturn(carrinho);

        var response = carrinhoService.adicionarItem(1L, new ItemCarrinhoRequest(10L, 3));

        assertEquals(5, response.itens().getFirst().quantidade());
        verify(carrinhoRepository).save(carrinho);
    }

    @Test
    void produtoInativoLanca409() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(produto(10L, false, 5)));
        assertThrows(BusinessException.class, () -> carrinhoService.adicionarItem(1L,
                new ItemCarrinhoRequest(10L, 1)));
    }

    @Test
    void produtoInexistenteLanca404() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(produtoRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> carrinhoService.adicionarItem(1L,
                new ItemCarrinhoRequest(10L, 1)));
    }

    @Test
    void usuarioInativoLanca404() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(false)));
        assertThrows(ResourceNotFoundException.class, () -> carrinhoService.buscar(1L));
        verify(carrinhoRepository, never()).buscarComItensEProdutosPorUsuarioId(any());
    }

    @Test
    void usuarioInexistenteLanca404() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> carrinhoService.buscar(1L));
    }

    @Test
    void carrinhoAusenteRetornaVazioSemPersistir() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.empty());

        var response = carrinhoService.buscar(1L);

        assertEquals(1L, response.usuarioId());
        assertTrue(response.itens().isEmpty());
        assertEquals(BigDecimal.ZERO, response.total());
        verify(carrinhoRepository, never()).save(any());
    }

    @Test
    void produtoDesativadoContinuaNoCarrinhoIndisponivel() {
        Usuario usuario = usuario(true);
        Carrinho carrinho = carrinho(usuario);
        carrinho.adicionar(produto(10L, false, 5), 2);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));

        var response = carrinhoService.buscar(1L);

        assertEquals(1, response.itens().size());
        assertFalse(response.itens().getFirst().disponivel());
    }

    @Test
    void quantidadeAcimaDoEstoqueLanca409() {
        Usuario usuario = usuario(true);
        Produto produto = produto(10L, true, 4);
        Carrinho carrinho = carrinho(usuario);
        carrinho.adicionar(produto, 2);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(produto));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));

        assertThrows(BusinessException.class, () -> carrinhoService.adicionarItem(1L,
                new ItemCarrinhoRequest(10L, 3)));
    }

    @Test
    void patchQuantidadeZeroRemoveItem() {
        Usuario usuario = usuario(true);
        Carrinho carrinho = carrinhoComProduto(usuario);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));
        when(carrinhoRepository.save(carrinho)).thenReturn(carrinho);

        var response = carrinhoService.atualizarItem(1L, 10L, new ItemCarrinhoUpdateRequest(0, null));

        assertTrue(response.itens().isEmpty());
        assertEquals(BigDecimal.ZERO, response.total());
    }

    @Test
    void patchSelecionadoFalseDesmarcaItem() {
        Usuario usuario = usuario(true);
        Carrinho carrinho = carrinhoComProduto(usuario);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));
        when(carrinhoRepository.save(carrinho)).thenReturn(carrinho);

        var response = carrinhoService.atualizarItem(1L, 10L, new ItemCarrinhoUpdateRequest(null, false));

        assertFalse(response.itens().getFirst().selecionado());
        assertEquals(BigDecimal.ZERO, response.total());
    }

    @Test
    void esvaziaCarrinho() {
        Usuario usuario = usuario(true);
        Carrinho carrinho = carrinhoComProduto(usuario);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));
        when(carrinhoRepository.save(carrinho)).thenReturn(carrinho);

        carrinhoService.esvaziar(1L);

        assertTrue(carrinho.getItens().isEmpty());
        verify(carrinhoRepository).save(carrinho);
    }

    private Usuario usuario(boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCpf("12345678901");
        usuario.setNome("Ana");
        usuario.setEmail("ana@example.com");
        usuario.setSenha("hash");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));
        usuario.setRole(Role.CLIENTE);
        usuario.setAtivo(ativo);
        return usuario;
    }

    private Produto produto(Long id, boolean ativo, int estoque) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome("Livro");
        produto.setPreco(new BigDecimal("10.00"));
        produto.setEstoque(estoque);
        produto.setAtivo(ativo);
        return produto;
    }

    private Carrinho carrinho(Usuario usuario) {
        Carrinho carrinho = new Carrinho();
        carrinho.setUsuario(usuario);
        return carrinho;
    }

    private Carrinho carrinhoComProduto(Usuario usuario) {
        Carrinho carrinho = carrinho(usuario);
        carrinho.adicionar(produto(10L, true, 5), 2);
        return carrinho;
    }
}
