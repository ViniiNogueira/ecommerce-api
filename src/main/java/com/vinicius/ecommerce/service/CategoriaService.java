package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.CategoriaRequest;
import com.vinicius.ecommerce.entity.Categoria;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CategoriaRepository;
import com.vinicius.ecommerce.repository.ProdutoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional
    public Categoria criar(CategoriaRequest request) {
        String nome = normalizar(request.nome());
        validarUnico(nome, null);
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    public List<Categoria> listar() { return categoriaRepository.findAll(); }

    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada: " + id));
    }

    @Transactional
    public Categoria atualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        String nome = normalizar(request.nome());
        validarUnico(nome, id);
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        if (produtoRepository.existsByCategoriaId(id)) {
            throw new BusinessException("Categoria possui produtos e não pode ser excluída");
        }
        try {
            categoriaRepository.delete(categoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("Categoria possui produtos e não pode ser excluída");
        }
    }

    private void validarUnico(String nome, Long id) {
        boolean existe = id == null ? categoriaRepository.existsByNomeIgnoreCase(nome)
                : categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id);
        if (existe) throw new BusinessException("Já existe categoria com esse nome");
    }

    private String normalizar(String nome) { return nome.trim().replaceAll("\\s+", " "); }
}
