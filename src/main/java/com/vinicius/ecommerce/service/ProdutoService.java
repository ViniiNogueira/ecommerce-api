package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.ProdutoRequest;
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

    @Transactional
    public Produto atualizar(Long id, ProdutoRequest request) {
        Produto produto = encontrar(id);
        preencher(produto, request);
        return produtoRepository.save(produto);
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
