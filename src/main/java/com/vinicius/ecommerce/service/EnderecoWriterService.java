package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.client.ViaCepResponse;
import com.vinicius.ecommerce.dto.request.EnderecoRequest;
import com.vinicius.ecommerce.dto.request.EnderecoUpdateRequest;
import com.vinicius.ecommerce.dto.response.EnderecoResponse;
import com.vinicius.ecommerce.entity.Endereco;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.EnderecoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnderecoWriterService {
    private final EnderecoRepository enderecoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public EnderecoResponse cadastrar(Long usuarioId, EnderecoRequest request, String cep, ViaCepResponse viaCep) {
        Usuario usuario = usuarioBloqueadoAtivo(usuarioId);
        List<Endereco> ativos = enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(usuarioId);
        boolean principal = ativos.isEmpty() || Boolean.TRUE.equals(request.principal());
        if (principal) desmarcarPrincipais(ativos, null);

        Endereco endereco = new Endereco();
        endereco.setUsuario(usuario);
        endereco.setNomeDestinatario(texto(request.nomeDestinatario()) ? request.nomeDestinatario().trim()
                : usuario.getNome());
        endereco.setCep(cep);
        aplicarDadosViaCep(endereco, viaCep);
        endereco.setNumero(request.numero().trim());
        endereco.setComplemento(texto(request.complemento()) ? request.complemento().trim() : null);
        endereco.setPrincipal(principal);
        endereco.setAtivo(true);
        return EnderecoResponse.from(enderecoRepository.save(endereco), usuarioId);
    }

    @Transactional
    public EnderecoResponse atualizar(Long usuarioId, Long enderecoId, EnderecoUpdateRequest request,
                                      String cep, ViaCepResponse viaCep) {
        usuarioBloqueadoAtivo(usuarioId);
        Endereco endereco = enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(enderecoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado: " + enderecoId));
        List<Endereco> ativos = enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(usuarioId);
        if (request.nomeDestinatario() != null) endereco.setNomeDestinatario(request.nomeDestinatario().trim());
        if (cep != null) {
            endereco.setCep(cep);
            if (viaCep != null) aplicarDadosViaCep(endereco, viaCep);
        }
        if (request.numero() != null) endereco.setNumero(request.numero().trim());
        if (Boolean.TRUE.equals(request.limparComplemento())) endereco.setComplemento(null);
        else if (request.complemento() != null) endereco.setComplemento(request.complemento().trim());
        if (request.principal() != null) {
            if (request.principal()) desmarcarPrincipais(ativos, enderecoId);
            endereco.setPrincipal(request.principal());
        }
        return EnderecoResponse.from(enderecoRepository.save(endereco), usuarioId);
    }

    @Transactional
    public void desativar(Long usuarioId, Long enderecoId) {
        usuarioBloqueadoAtivo(usuarioId);
        Endereco endereco = enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(enderecoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado: " + enderecoId));
        boolean eraPrincipal = Boolean.TRUE.equals(endereco.getPrincipal());
        endereco.setAtivo(false);
        endereco.setPrincipal(false);
        enderecoRepository.saveAndFlush(endereco);
        if (eraPrincipal) {
            List<Endereco> ativos = enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(usuarioId);
            Long novoPrincipalId = ativos.isEmpty() ? null : ativos.getFirst().getId();
            for (Endereco ativo : ativos) {
                boolean principal = ativo.getId().equals(novoPrincipalId);
                if (!Boolean.valueOf(principal).equals(ativo.getPrincipal())) {
                    ativo.setPrincipal(principal);
                    enderecoRepository.save(ativo);
                }
            }
        }
    }

    private Usuario usuarioBloqueadoAtivo(Long usuarioId) {
        Usuario usuario = usuarioRepository.buscarPorIdComBloqueio(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
        if (!usuario.isAtivo()) throw new ResourceNotFoundException("Usuário não encontrado: " + usuarioId);
        return usuario;
    }

    private void desmarcarPrincipais(List<Endereco> enderecos, Long manterId) {
        for (Endereco existente : enderecos) {
            if (Boolean.TRUE.equals(existente.getPrincipal()) && !existente.getId().equals(manterId)) {
                existente.setPrincipal(false);
                enderecoRepository.save(existente);
            }
        }
    }

    private void aplicarDadosViaCep(Endereco endereco, ViaCepResponse viaCep) {
        endereco.setLogradouro(viaCep.logradouro());
        endereco.setBairro(viaCep.bairro());
        endereco.setCidade(viaCep.localidade());
        endereco.setUf(viaCep.uf());
    }

    private boolean texto(String valor) { return valor != null && !valor.isBlank(); }
}
