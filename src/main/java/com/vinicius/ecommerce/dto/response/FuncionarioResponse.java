package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Funcionario;
import com.vinicius.ecommerce.entity.Role;

public record FuncionarioResponse(Long id, Long usuarioId, String nomeUsuario, String emailUsuario,
                                  Role role, Long cargoId, String cargoNome, boolean ativo) {
    public static FuncionarioResponse from(Funcionario funcionario) {
        return new FuncionarioResponse(funcionario.getId(), funcionario.getUsuario().getId(),
                funcionario.getUsuario().getNome(), funcionario.getUsuario().getEmail(),
                funcionario.getUsuario().getRole(), funcionario.getCargo().getId(),
                funcionario.getCargo().getNome(), Boolean.TRUE.equals(funcionario.getAtivo()));
    }
}
