package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.UsuarioRequest;
import com.vinicius.ecommerce.dto.request.UsuarioUpdateRequest;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.PedidoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PedidoRepository pedidoRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UsuarioService usuarioService;

    @Test
    public void criaUsuarioValidado() {
        UsuarioRequest dto = new UsuarioRequest(
                "46720157850", "José", "jose@exemplo.com", "123456",
                LocalDate.of(2000, 1, 1));

        Mockito.when(usuarioRepository.save(Mockito.any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = usuarioService.criar(dto);

        Assertions.assertEquals("José", resultado.getNome());
        Assertions.assertEquals("jose@exemplo.com", resultado.getEmail());
        Mockito.verify(usuarioRepository).save(Mockito.any(Usuario.class));

    }

    @Test
    void cadastroNormalizaCodificaSenhaEAtribuiCliente() {
        UsuarioRequest request = request();
        when(passwordEncoder.encode(request.senha())).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario usuario = usuarioService.criar(request);

        assertEquals("12345678901", usuario.getCpf());
        assertEquals("Ana Silva", usuario.getNome());
        assertEquals("ana@example.com", usuario.getEmail());
        assertEquals("hash", usuario.getSenha());
        assertEquals(Role.CLIENTE, usuario.getRole());
        assertTrue(usuario.isAtivo());
        verify(passwordEncoder).encode(request.senha());
    }

    @Test
    void cpfDuplicadoNaoSalva() {
        when(usuarioRepository.existsByCpf("12345678901")).thenReturn(true);
        assertThrows(BusinessException.class, () -> usuarioService.criar(request()));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void emailDuplicadoNaoSalva() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(true);
        assertThrows(BusinessException.class, () -> usuarioService.criar(request()));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void atualizarPreservaCpfSenhaERole() {
        Usuario usuario = usuario();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        usuarioService.atualizar(1L, new UsuarioUpdateRequest(" NOVO@EXAMPLE.COM ",
                " Ana  Silva ", LocalDate.of(1990, 1, 1)));

        assertEquals("12345678901", usuario.getCpf());
        assertEquals("hash", usuario.getSenha());
        assertEquals(Role.CLIENTE, usuario.getRole());
        assertEquals("novo@example.com", usuario.getEmail());
    }

    @Test
    void patchAtualizaSomenteNome() {
        Usuario usuario = usuario();
        LocalDate nascimentoOriginal = usuario.getDataNascimento();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        usuarioService.atualizar(1L, new UsuarioUpdateRequest(null, "  Nome  Novo ", null));

        assertEquals("Nome Novo", usuario.getNome());
        assertEquals("ana@example.com", usuario.getEmail());
        assertEquals(nascimentoOriginal, usuario.getDataNascimento());
    }

    @Test
    void patchComCamposNulosOuBlankMantemDadosEIgnoraDuplicidade() {
        Usuario usuario = usuario();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        usuarioService.atualizar(1L, new UsuarioUpdateRequest("   ", "", null));

        assertEquals("Ana Silva", usuario.getNome());
        assertEquals("ana@example.com", usuario.getEmail());
        assertEquals(LocalDate.of(1990, 1, 1), usuario.getDataNascimento());
        verify(usuarioRepository, never()).existsByEmailIgnoreCaseAndIdNot(any(), any());
    }

    @Test
    void patchConflitoDeEmailLancaBusinessException() {
        Usuario usuario = usuario();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailIgnoreCaseAndIdNot("outro@example.com", 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> usuarioService.atualizar(1L,
                new UsuarioUpdateRequest(" OUTRO@EXAMPLE.COM ", null, null)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void patchIdInexistenteRetorna404() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> usuarioService.atualizar(99L,
                new UsuarioUpdateRequest(null, "Nome", null)));
    }

    @Test
    void deleteDesativaSemRemover() {
        Usuario usuario = usuario();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(pedidoRepository.existsByUsuarioIdAndStatusIn(1L, java.util.List.of(
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.PREPARANDO, StatusPedido.EM_ENTREGA)))
                .thenReturn(false);

        usuarioService.desativar(1L);

        assertFalse(usuario.isAtivo());
        verify(usuarioRepository).save(usuario);
        verify(usuarioRepository, never()).delete(any());
    }

    @Test
    void deleteBloqueiaUsuarioComPedidoEmAndamento() {
        Usuario usuario = usuario();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(pedidoRepository.existsByUsuarioIdAndStatusIn(1L, java.util.List.of(
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.PREPARANDO, StatusPedido.EM_ENTREGA)))
                .thenReturn(true);

        assertThrows(BusinessException.class, () -> usuarioService.desativar(1L));

        assertTrue(usuario.isAtivo());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void buscaUsuarioInativoRetorna404() {
        Usuario usuario = usuario();
        usuario.setAtivo(false);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        assertThrows(ResourceNotFoundException.class, () -> usuarioService.buscar(1L));
    }

    private UsuarioRequest request() {
        return new UsuarioRequest("123.456.789-01", " Ana  Silva ", " ANA@EXAMPLE.COM ",
                "senha-segura", LocalDate.of(1990, 1, 1));
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCpf("12345678901");
        usuario.setNome("Ana Silva");
        usuario.setEmail("ana@example.com");
        usuario.setSenha("hash");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));
        usuario.setRole(Role.CLIENTE);
        usuario.setAtivo(true);
        return usuario;
    }
}
