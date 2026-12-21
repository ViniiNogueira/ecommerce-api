package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.dto.request.FuncionarioCargoRequest;
import com.vinicius.ecommerce.dto.request.FuncionarioRequest;
import com.vinicius.ecommerce.entity.Cargo;
import com.vinicius.ecommerce.entity.Funcionario;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CargoRepository;
import com.vinicius.ecommerce.repository.FuncionarioRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FuncionarioServiceTest {
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CargoRepository cargoRepository;
    @InjectMocks private FuncionarioService funcionarioService;

    @Test
    void cadastraEntregadorComCargo() {
        Usuario usuario = usuario(Role.ENTREGADOR, true);
        Cargo cargo = cargo(2L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(funcionarioRepository.existsByUsuarioId(1L)).thenReturn(false);
        when(cargoRepository.findById(2L)).thenReturn(Optional.of(cargo));
        when(funcionarioRepository.save(any(Funcionario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = funcionarioService.criar(new FuncionarioRequest(1L, 2L));

        assertEquals(Role.ENTREGADOR, response.role());
        assertEquals(2L, response.cargoId());
    }

    @Test
    void rejeitaUsuarioCliente() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Role.CLIENTE, true)));
        assertThrows(BusinessException.class,
                () -> funcionarioService.criar(new FuncionarioRequest(1L, 2L)));
        verify(funcionarioRepository, never()).save(any());
    }

    @Test
    void rejeitaUsuarioInativo() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Role.GERENTE, false)));
        assertThrows(BusinessException.class,
                () -> funcionarioService.criar(new FuncionarioRequest(1L, 2L)));
    }

    @Test
    void rejeitaUsuarioJaAssociado() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Role.GERENTE, true)));
        when(funcionarioRepository.existsByUsuarioId(1L)).thenReturn(true);
        assertThrows(BusinessException.class,
                () -> funcionarioService.criar(new FuncionarioRequest(1L, 2L)));
    }

    @Test
    void rejeitaUsuarioInexistente() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> funcionarioService.criar(new FuncionarioRequest(1L, 2L)));
    }

    @Test
    void alteraCargoEDesativaLogicamente() {
        Funcionario funcionario = funcionario(usuario(Role.GERENTE, true), cargo(2L));
        when(funcionarioRepository.findWithUsuarioAndCargoById(3L)).thenReturn(Optional.of(funcionario));
        when(cargoRepository.findById(4L)).thenReturn(Optional.of(cargo(4L)));
        when(funcionarioRepository.save(funcionario)).thenReturn(funcionario);

        var atualizado = funcionarioService.alterarCargo(3L, new FuncionarioCargoRequest(4L));
        var desativado = funcionarioService.alterarAtivo(3L, false);

        assertEquals(4L, atualizado.cargoId());
        assertFalse(desativado.ativo());
    }

    private Usuario usuario(Role role, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCpf("12345678901");
        usuario.setNome("Rui");
        usuario.setEmail("rui@example.com");
        usuario.setSenha("hash");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));
        usuario.setRole(role);
        usuario.setAtivo(ativo);
        return usuario;
    }

    private Cargo cargo(Long id) {
        Cargo cargo = new Cargo();
        cargo.setId(id);
        cargo.setNome("Entregador");
        cargo.setSalarioBase(new BigDecimal("3000.00"));
        return cargo;
    }

    private Funcionario funcionario(Usuario usuario, Cargo cargo) {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(3L);
        funcionario.setUsuario(usuario);
        funcionario.setCargo(cargo);
        funcionario.setAtivo(true);
        return funcionario;
    }
}
