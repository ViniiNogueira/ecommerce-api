package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Endereco;

public record EnderecoResponse(Long id, Long usuarioId, String nomeDestinatario, String cep,
                               String logradouro, String numero, String complemento,
                               String bairro, String cidade, String uf, Boolean principal, Boolean ativo) {
    public static EnderecoResponse from(Endereco endereco, Long usuarioId) {
        return new EnderecoResponse(endereco.getId(), usuarioId, endereco.getNomeDestinatario(),
                endereco.getCep(), endereco.getLogradouro(), endereco.getNumero(), endereco.getComplemento(),
                endereco.getBairro(), endereco.getCidade(), endereco.getUf(),
                endereco.getPrincipal(), endereco.getAtivo());
    }
}
