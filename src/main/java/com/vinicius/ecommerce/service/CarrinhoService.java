package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.ItemCarrinhoRequest;
import com.vinicius.ecommerce.dto.request.ItemCarrinhoUpdateRequest;
import com.vinicius.ecommerce.dto.response.CarrinhoResponse;
import com.vinicius.ecommerce.entity.Carrinho;
import com.vinicius.ecommerce.entity.ItemCarrinho;
import com.vinicius.ecommerce.entity.Produto;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CarrinhoRepository;
import com.vinicius.ecommerce.repository.ProdutoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CarrinhoService {
    private final CarrinhoRepository carrinhoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;

    public CarrinhoResponse buscar(Long usuarioId) {
        validarUsuarioAtivo(usuarioId);
        return carrinhoRepository.buscarComItensEProdutosPorUsuarioId(usuarioId)
                .map(carrinho -> CarrinhoResponse.from(usuarioId, carrinho))
                .orElseGet(() -> CarrinhoResponse.vazio(usuarioId));
    }

    @Transactional
    public CarrinhoResponse adicionarItem(Long usuarioId, ItemCarrinhoRequest request) {
        Usuario usuario = validarUsuarioAtivo(usuarioId);
        Produto produto = buscarProduto(request.produtoId());
        validarProdutoAtivo(produto);

        Carrinho carrinho = carrinhoRepository.buscarComItensEProdutosPorUsuarioId(usuarioId)
                .orElseGet(() -> {
                    Carrinho novo = new Carrinho();
                    novo.setUsuario(usuario);
                    return novo;
                });
        ItemCarrinho existente = encontrarItem(carrinho, produto.getId());
        long quantidadeFinal = request.quantidade()
                + (existente == null ? 0L : existente.getQuantidade());
        validarEstoque(produto, quantidadeFinal);
        carrinho.adicionar(produto, request.quantidade());
        return CarrinhoResponse.from(usuarioId, carrinhoRepository.save(carrinho));
    }

    @Transactional
    public CarrinhoResponse atualizarItem(Long usuarioId, Long produtoId, ItemCarrinhoUpdateRequest request) {
        validarUsuarioAtivo(usuarioId);
        Carrinho carrinho = buscarCarrinhoComItens(usuarioId);
        ItemCarrinho item = encontrarItem(carrinho, produtoId);
        if (item == null) throw itemNaoEncontrado(produtoId);

        if (request.quantidade() != null) {
            if (request.quantidade() == 0) {
                carrinho.remover(produtoId);
            } else {
                Produto produto = buscarProduto(produtoId);
                validarProdutoAtivo(produto);
                validarEstoque(produto, request.quantidade());
                item.setQuantidade(request.quantidade());
            }
        }
        if (request.selecionado() != null && request.quantidade() == null) {
            item.setSelecionado(request.selecionado());
        } else if (request.selecionado() != null && request.quantidade() > 0) {
            item.setSelecionado(request.selecionado());
        }
        return CarrinhoResponse.from(usuarioId, carrinhoRepository.save(carrinho));
    }

    @Transactional
    public void removerItem(Long usuarioId, Long produtoId) {
        validarUsuarioAtivo(usuarioId);
        Carrinho carrinho = buscarCarrinhoComItens(usuarioId);
        if (!carrinho.remover(produtoId)) throw itemNaoEncontrado(produtoId);
        carrinhoRepository.save(carrinho);
    }

    @Transactional
    public void esvaziar(Long usuarioId) {
        validarUsuarioAtivo(usuarioId);
        carrinhoRepository.buscarComItensEProdutosPorUsuarioId(usuarioId).ifPresent(carrinho -> {
            carrinho.esvaziar();
            carrinhoRepository.save(carrinho);
        });
    }

    private Usuario validarUsuarioAtivo(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
        if (!usuario.isAtivo()) throw new ResourceNotFoundException("Usuário não encontrado: " + usuarioId);
        return usuario;
    }

    private Produto buscarProduto(Long produtoId) {
        return produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: " + produtoId));
    }

    private void validarProdutoAtivo(Produto produto) {
        if (!produto.isAtivo()) throw new BusinessException("Produto inativo: " + produto.getId());
    }

    private void validarEstoque(Produto produto, long quantidade) {
        if (quantidade > produto.getEstoque()) {
            throw new BusinessException("Quantidade solicitada excede o estoque disponível");
        }
    }

    private Carrinho buscarCarrinhoComItens(Long usuarioId) {
        return carrinhoRepository.buscarComItensEProdutosPorUsuarioId(usuarioId)
                .orElseThrow(() -> itemNaoEncontrado(null));
    }

    private ItemCarrinho encontrarItem(Carrinho carrinho, Long produtoId) {
        return carrinho.getItens().stream()
                .filter(item -> item.getProduto().getId().equals(produtoId))
                .findFirst().orElse(null);
    }

    private ResourceNotFoundException itemNaoEncontrado(Long produtoId) {
        return new ResourceNotFoundException(produtoId == null
                ? "Carrinho ou item não encontrado" : "Item não encontrado no carrinho: " + produtoId);
    }
}
