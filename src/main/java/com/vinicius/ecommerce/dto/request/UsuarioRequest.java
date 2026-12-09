package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.hibernate.validator.constraints.br.CPF;

public record UsuarioRequest(

//        a anotacao @CPF faz o calculo matematico para verificar se o CPF é valido,
//        masss nao consulta nenhuma AI do governo, entao pode ser que sejam aceitos cpf inexistentes.
        @NotBlank @CPF String cpf,
        @NotBlank String nome,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotNull @Past LocalDate dataNascimento) {}
