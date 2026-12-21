package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.client.ViaCepClient;
import com.vinicius.ecommerce.client.ViaCepResponse;
import com.vinicius.ecommerce.dto.request.EnderecoRequest;
import com.vinicius.ecommerce.dto.request.EnderecoUpdateRequest;
import com.vinicius.ecommerce.entity.Endereco;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.CepInvalidoException;
import com.vinicius.ecommerce.exception.CepNaoEncontradoException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.exception.ViaCepUnavailableException;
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
class EnderecoServiceTest {
    @Mock private EnderecoRepository enderecoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ViaCepClient viaCepClient;
    @Mock private EnderecoWriterService enderecoWriterService;
    @InjectMocks private EnderecoService enderecoService;

    @Test
    void cadastroNormalizaCepEConsultaViaCep() {
        Usuario usuario = usuario(true);
        ViaCepResponse viaCep = viaCep();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(viaCepClient.consultar("01001000")).thenReturn(viaCep);
        when(enderecoWriterService.cadastrar(1L, request(), "01001000", viaCep))
                .thenReturn(responseEndereco());

        var response = enderecoService.cadastrar(1L, request());

        assertEquals("01001000", response.cep());
        verify(viaCepClient).consultar("01001000");
    }

    @Test
    void cepInvalidoFalhaAntesDaViaCep() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        assertThrows(CepInvalidoException.class,
                () -> enderecoService.cadastrar(1L, new EnderecoRequest("123", "1", null, null, null)));
        verify(viaCepClient, never()).consultar(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void usuarioInexistenteNaoChamaViaCep() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> enderecoService.cadastrar(1L, request()));
        verify(viaCepClient, never()).consultar(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void viaCepIndisponivelPropaga503() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(viaCepClient.consultar("01001000")).thenThrow(new ViaCepUnavailableException(new RuntimeException()));
        assertThrows(ViaCepUnavailableException.class, () -> enderecoService.cadastrar(1L, request()));
        verify(enderecoWriterService, never()).cadastrar(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void cepNaoEncontradoNaoPersisteEndereco() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(viaCepClient.consultar("01001000"))
                .thenThrow(new CepNaoEncontradoException("CEP não encontrado"));
        assertThrows(CepNaoEncontradoException.class, () -> enderecoService.cadastrar(1L, request()));
        verify(enderecoWriterService, never()).cadastrar(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void timeoutDaViaCepPropaga503() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(viaCepClient.consultar("01001000"))
                .thenThrow(new ViaCepUnavailableException(new java.net.SocketTimeoutException()));
        assertThrows(ViaCepUnavailableException.class, () -> enderecoService.cadastrar(1L, request()));
    }

    @Test
    void usuarioInativoNaoPodeCadastrar() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(false)));
        assertThrows(ResourceNotFoundException.class, () -> enderecoService.cadastrar(1L, request()));
        verify(viaCepClient, never()).consultar(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void buscaNaoPermiteEnderecoDeOutroUsuario() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(true)));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(8L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> enderecoService.buscar(1L, 8L));
    }

    @Test
    void patchSemMudancaDeCepNaoConsultaViaCep() {
        Usuario usuario = usuario(true);
        Endereco endereco = endereco(usuario);
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(8L, 1L)).thenReturn(Optional.of(endereco));
        when(enderecoWriterService.atualizar(1L, 8L,
                new EnderecoUpdateRequest(null, null, "100A", null, null, null), null, null))
                .thenReturn(responseEndereco());

        enderecoService.atualizar(1L, 8L,
                new EnderecoUpdateRequest(null, null, "100A", null, null, null));

        verify(viaCepClient, never()).consultar(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void patchCepAlteradoConsultaNovamente() {
        Usuario usuario = usuario(true);
        Endereco endereco = endereco(usuario);
        EnderecoUpdateRequest request = new EnderecoUpdateRequest(null, "22222-222", null, null, null, null);
        ViaCepResponse viaCep = viaCep();
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(8L, 1L)).thenReturn(Optional.of(endereco));
        when(viaCepClient.consultar("22222222")).thenReturn(viaCep);
        when(enderecoWriterService.atualizar(1L, 8L, request, "22222222", viaCep))
                .thenReturn(responseEndereco());

        enderecoService.atualizar(1L, 8L, request);

        verify(viaCepClient).consultar("22222222");
    }

    @Test
    void listaMapeiaSomenteEnderecosAtivos() {
        Usuario usuario = usuario(true);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(1L))
                .thenReturn(List.of(endereco(usuario)));

        var resposta = enderecoService.listar(1L);

        assertEquals(1, resposta.size());
        assertEquals(1L, resposta.getFirst().usuarioId());
    }

    private EnderecoRequest request() {
        return new EnderecoRequest("01.001-000", "42", "apto 3", null, null);
    }

    private ViaCepResponse viaCep() {
        return new ViaCepResponse("01001-000", "Praça da Sé", "", "Sé", "São Paulo", "SP", false);
    }

    private Usuario usuario(boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana");
        usuario.setCpf("12345678901");
        usuario.setEmail("ana@example.com");
        usuario.setSenha("hash");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));
        usuario.setRole(Role.CLIENTE);
        usuario.setAtivo(ativo);
        return usuario;
    }

    private Endereco endereco(Usuario usuario) {
        Endereco endereco = new Endereco();
        endereco.setId(8L);
        endereco.setUsuario(usuario);
        endereco.setNomeDestinatario("Ana");
        endereco.setCep("01001000");
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("42");
        endereco.setBairro("Sé");
        endereco.setCidade("São Paulo");
        endereco.setUf("SP");
        endereco.setPrincipal(true);
        endereco.setAtivo(true);
        return endereco;
    }

    private com.vinicius.ecommerce.dto.response.EnderecoResponse responseEndereco() {
        return new com.vinicius.ecommerce.dto.response.EnderecoResponse(8L, 1L, "Ana", "01001000",
                "Praça da Sé", "42", null, "Sé", "São Paulo", "SP", true, true);
    }
}
