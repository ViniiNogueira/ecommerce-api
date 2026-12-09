package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record UsuarioUpdateRequest(
        @Pattern(regexp = "(?s)^\\s*$|^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") String email,
        String nome,
        @Past LocalDate dataNascimento) {}

/*
* Foi criado para update, pois nao pode alterar o cpf e nem a senha
* */
