package com.vinicius.ecommerce.config;

import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@RequiredArgsConstructor
@ExtendWith(MockitoExtension.class)
class GerenteInicialTest {
    @InjectMocks
    private GerenteInicial gerenteInicial;

    @Mock
    private final Usuario usuario;

    @Mock
    private final UsuarioRepository usuarioRepository;

    @Mock
    private final PasswordEncoder passwordEncoder;

    @Test
    void adicionaGerenteInicialQuandoRodarApi() {

        // preenche os campos com @Value, sem o Spring eles ficariam null.
        ReflectionTestUtils.setField(gerenteInicial, "email", " gerente@Exemplo.dev ");
        ReflectionTestUtils.setField(gerenteInicial, "senha", "123456");

        Mockito.when(usuarioRepository.findByEmail("gerente@Exemplo.dev")).thenReturn(Optional.empty());
        Mockito.when(passwordEncoder.encode("123456")).thenReturn("hash");

        gerenteInicial.run();

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
    }
}