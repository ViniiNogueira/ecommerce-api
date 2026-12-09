package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.ProdutoRequest;
import com.vinicius.ecommerce.dto.request.ProdutoUpdateRequest;
import com.vinicius.ecommerce.dto.response.ProdutoResponse;
import com.vinicius.ecommerce.entity.Categoria;
import com.vinicius.ecommerce.entity.Produto;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CategoriaRepository;
import com.vinicius.ecommerce.repository.ProdutoRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProdutoService {
    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional
    public Produto criar(ProdutoRequest request) {
        Produto produto = new Produto();
        preencher(produto, request);
        produto.setAtivo(true);
        return produtoRepository.save(produto);
    }

    public Produto buscar(Long id) { return encontrar(id); }

//     nesse metodo ele pode alterar tanto só um campo ou todos
    @Transactional
    public ProdutoResponse atualizarParcial(Long id, ProdutoUpdateRequest request) {
        Produto produto = encontrar(id);
        if (request.nome() != null && !request.nome().isBlank()) {
            produto.setNome(request.nome().trim());
        }
        if (request.descricao() != null && !request.descricao().isBlank()) {
            produto.setDescricao(request.descricao().trim());
        }
        if (request.preco() != null) {
            produto.setPreco(request.preco());
        }
        if (request.estoque() != null) {
            produto.setEstoque(request.estoque());
        }
        if (request.categoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(request.categoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Categoria não encontrada: " + request.categoriaId()));
            produto.setCategoria(categoria);
        }
        if (request.ativo() != null) {
            produto.setAtivo(request.ativo());
        }
        return ProdutoResponse.from(produtoRepository.save(produto));
    }

    public Page<Produto> listar(String nome, Long categoriaId, BigDecimal precoMin,
                                BigDecimal precoMax, Pageable pageable) {
        return produtoRepository.buscarAtivos(nome == null ? null : nome.trim(), categoriaId,
                precoMin, precoMax, pageable);
    }

    @Transactional
    public void desativar(Long id) {
        Produto produto = encontrar(id);
        produto.setAtivo(false);
        produtoRepository.save(produto);
    }

//    busca por id
    private Produto encontrar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: " + id));
    }


    private void preencher(Produto produto, ProdutoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada: " + request.categoriaId()));
        produto.setNome(request.nome().trim());
        produto.setDescricao(request.descricao());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
        produto.setCategoria(categoria);
    }
}
