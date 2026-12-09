package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Usuario;
import java.time.LocalDate;
import com.vinicius.ecommerce.entity.Role;

public record UsuarioResponse(Long id, String cpf, String nome, String email,
                              LocalDate dataNascimento, Role role, boolean ativo) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getCpf(), usuario.getNome(),
                usuario.getEmail(), usuario.getDataNascimento(), usuario.getRole(), usuario.isAtivo());
    }
}
