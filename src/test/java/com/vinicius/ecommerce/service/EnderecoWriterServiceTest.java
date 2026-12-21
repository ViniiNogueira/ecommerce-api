package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.client.ViaCepResponse;
import com.vinicius.ecommerce.dto.request.EnderecoRequest;
import com.vinicius.ecommerce.dto.request.EnderecoUpdateRequest;
import com.vinicius.ecommerce.entity.Endereco;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.repository.EnderecoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnderecoWriterServiceTest {
    @Mock private EnderecoRepository enderecoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private EnderecoWriterService service;

    @Test
    void primeiroEnderecoSempreViraPrincipal() {
        Usuario usuario = usuario();
        when(usuarioRepository.buscarPorIdComBloqueio(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(1L)).thenReturn(List.of());
        when(enderecoRepository.save(org.mockito.ArgumentMatchers.any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.cadastrar(1L,
                new EnderecoRequest("01001000", "42", null, null, false), "01001000", viaCep());

        assertTrue(response.principal());
        verify(usuarioRepository).buscarPorIdComBloqueio(1L);
    }

    @Test
    void definirPrincipalDesmarcaOsDemais() {
        Usuario usuario = usuario();
        Endereco principalAtual = endereco(usuario, 10L, true);
        Endereco alvo = endereco(usuario, 20L, false);
        when(usuarioRepository.buscarPorIdComBloqueio(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(20L, 1L)).thenReturn(Optional.of(alvo));
        when(enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(1L))
                .thenReturn(List.of(principalAtual, alvo));
        when(enderecoRepository.save(org.mockito.ArgumentMatchers.any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.atualizar(1L, 20L, new EnderecoUpdateRequest(null, null, null, null, true, null), null, null);

        assertFalse(principalAtual.getPrincipal());
        assertTrue(alvo.getPrincipal());
    }

    @Test
    void desativarPrincipalPromoveEnderecoAtivoMaisAntigo() {
        Usuario usuario = usuario();
        Endereco principal = endereco(usuario, 10L, true);
        Endereco proximo = endereco(usuario, 20L, false);
        when(usuarioRepository.buscarPorIdComBloqueio(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(10L, 1L)).thenReturn(Optional.of(principal));
        when(enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(1L)).thenReturn(List.of(proximo));

        service.desativar(1L, 10L);

        assertFalse(principal.getAtivo());
        assertTrue(proximo.getPrincipal());
        verify(enderecoRepository).saveAndFlush(principal);
    }

    @Test
    void patchPermiteLimparComplementoExplicitamente() {
        Usuario usuario = usuario();
        Endereco endereco = endereco(usuario, 20L, false);
        endereco.setComplemento("bloco A");
        when(usuarioRepository.buscarPorIdComBloqueio(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(20L, 1L)).thenReturn(Optional.of(endereco));
        when(enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(1L)).thenReturn(List.of(endereco));
        when(enderecoRepository.save(endereco)).thenReturn(endereco);

        service.atualizar(1L, 20L, new EnderecoUpdateRequest(null, null, null, null, null, true), null, null);

        org.junit.jupiter.api.Assertions.assertNull(endereco.getComplemento());
    }

    @Test
    void desativacaoLogicaDesmarcaEnderecoSemPrincipal() {
        Usuario usuario = usuario();
        Endereco endereco = endereco(usuario, 30L, false);
        when(usuarioRepository.buscarPorIdComBloqueio(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(30L, 1L)).thenReturn(Optional.of(endereco));

        service.desativar(1L, 30L);

        assertFalse(endereco.getAtivo());
        verify(enderecoRepository).saveAndFlush(endereco);
    }

    private ViaCepResponse viaCep() {
        return new ViaCepResponse("01001000", "Praça da Sé", "", "Sé", "São Paulo", "SP", false);
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana");
        usuario.setCpf("12345678901");
        usuario.setEmail("ana@example.com");
        usuario.setSenha("hash");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));
        usuario.setRole(Role.CLIENTE);
        usuario.setAtivo(true);
        return usuario;
    }

    private Endereco endereco(Usuario usuario, Long id, boolean principal) {
        Endereco endereco = new Endereco();
        endereco.setId(id);
        endereco.setUsuario(usuario);
        endereco.setNomeDestinatario("Ana");
        endereco.setCep("01001000");
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("42");
        endereco.setBairro("Sé");
        endereco.setCidade("São Paulo");
        endereco.setUf("SP");
        endereco.setPrincipal(principal);
        endereco.setAtivo(true);
        return endereco;
    }
}
