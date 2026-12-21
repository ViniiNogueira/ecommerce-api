package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record EnderecoRequest(
        @NotBlank String cep,
        @NotBlank String numero,
        String complemento,
        String nomeDestinatario,
        Boolean principal) {}
