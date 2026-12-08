package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Categoria;

public record CategoriaResponse(Long id, String nome) {
    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome());
    }
}
