package com.vinicius.ecommerce.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;

public record EnderecoUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "não pode conter somente espaços") String nomeDestinatario,
        @Pattern(regexp = "(?s).*\\S.*", message = "não pode conter somente espaços") String cep,
        @Pattern(regexp = "(?s).*\\S.*", message = "não pode conter somente espaços") String numero,
        @Pattern(regexp = "(?s).*\\S.*", message = "não pode conter somente espaços") String complemento,
        Boolean principal,
        Boolean limparComplemento) {
    @AssertTrue(message = "Informe ao menos um campo para atualizar")
    @Schema(hidden = true)
    public boolean isUpdateValid() {
        return nomeDestinatario != null || cep != null || numero != null || complemento != null
                || principal != null || Boolean.TRUE.equals(limparComplemento);
    }

    @AssertTrue(message = "Use limparComplemento ou complemento, não ambos")
    @Schema(hidden = true)
    public boolean isComplementUpdateValid() {
        return !Boolean.TRUE.equals(limparComplemento) || complemento == null;
    }
}
