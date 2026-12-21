package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.client.ViaCepClient;
import com.vinicius.ecommerce.client.ViaCepResponse;
import com.vinicius.ecommerce.dto.request.EnderecoRequest;
import com.vinicius.ecommerce.dto.request.EnderecoUpdateRequest;
import com.vinicius.ecommerce.dto.response.EnderecoResponse;
import com.vinicius.ecommerce.entity.Endereco;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.CepInvalidoException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.EnderecoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnderecoService {
    private final EnderecoRepository enderecoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ViaCepClient viaCepClient;
    private final EnderecoWriterService enderecoWriterService;

    public EnderecoResponse cadastrar(Long usuarioId, EnderecoRequest request) {
        Usuario usuario = validarUsuarioAtivo(usuarioId);
        String cep = normalizarCep(request.cep());
        ViaCepResponse viaCep = viaCepClient.consultar(cep);
        return enderecoWriterService.cadastrar(usuarioId, request, cep, viaCep);
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponse> listar(Long usuarioId) {
        validarUsuarioAtivo(usuarioId);
        return enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(usuarioId).stream()
                .map(endereco -> EnderecoResponse.from(endereco, usuarioId)).toList();
    }

    @Transactional(readOnly = true)
    public EnderecoResponse buscar(Long usuarioId, Long enderecoId) {
        validarUsuarioAtivo(usuarioId);
        return buscarAtivo(usuarioId, enderecoId)
                .map(endereco -> EnderecoResponse.from(endereco, usuarioId))
                .orElseThrow(() -> enderecoNaoEncontrado(enderecoId));
    }

    public EnderecoResponse atualizar(Long usuarioId, Long enderecoId, EnderecoUpdateRequest request) {
        Endereco atual = buscarAtivo(usuarioId, enderecoId).orElseThrow(() -> enderecoNaoEncontrado(enderecoId));
        if (!Boolean.TRUE.equals(atual.getUsuario().isAtivo())) throw enderecoNaoEncontrado(enderecoId);

        String cep = null;
        ViaCepResponse viaCep = null;
        if (request.cep() != null) {
            cep = normalizarCep(request.cep());
            if (!cep.equals(atual.getCep())) viaCep = viaCepClient.consultar(cep);
        }
        return enderecoWriterService.atualizar(usuarioId, enderecoId, request, cep, viaCep);
    }

    public void desativar(Long usuarioId, Long enderecoId) {
        validarUsuarioAtivo(usuarioId);
        enderecoWriterService.desativar(usuarioId, enderecoId);
    }

    private Usuario validarUsuarioAtivo(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
    }

    private java.util.Optional<Endereco> buscarAtivo(Long usuarioId, Long enderecoId) {
        return enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(enderecoId, usuarioId);
    }

    private String normalizarCep(String cepInformado) {
        String cep = cepInformado.replaceAll("\\D", "");
        if (!cep.matches("\\d{8}")) throw new CepInvalidoException("CEP deve conter exatamente 8 dígitos");
        return cep;
    }

    private ResourceNotFoundException enderecoNaoEncontrado(Long id) {
        return new ResourceNotFoundException("Endereço não encontrado: " + id);
    }
}
