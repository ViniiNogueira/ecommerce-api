package com.vinicius.ecommerce.exception;

public class ViaCepUnavailableException extends RuntimeException {
    public ViaCepUnavailableException(Throwable cause) {
        super("Serviço de consulta de CEP temporariamente indisponível", cause);
    }
}
