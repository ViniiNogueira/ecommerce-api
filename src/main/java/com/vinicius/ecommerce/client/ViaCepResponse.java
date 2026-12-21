package com.vinicius.ecommerce.client;

public record ViaCepResponse(String cep, String logradouro, String complemento,
                             String bairro, String localidade, String uf, Boolean erro) {}
