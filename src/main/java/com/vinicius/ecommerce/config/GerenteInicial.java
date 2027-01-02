package com.vinicius.ecommerce.config;

import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class GerenteInicial implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.gerente.email:}")
    private String email;

    @Value("${app.gerente.senha:}")
    private String senha;

    /*
    O run vem da interface CommandLineRunner.
    O Spring chama esse método automaticamente, uma vez, quando a aplicação termina de subir.
    Por isso serve para tarefas de inicialização, como criar o primeiro gerente.
    Você nunca o chama
    só precisa que a classe seja um @Component e tenha implements CommandLineRunner
     */
    @Override
    public void run(String... args) {
        if (email.isBlank() || senha.isBlank()) return;

        String emailNormalizado = email.trim().toLowerCase();
        if (usuarioRepository.findByEmail(emailNormalizado).isPresent()) return;

        Usuario gerente = new Usuario();
        gerente.setNome("Gerente");
        gerente.setEmail(emailNormalizado);
        gerente.setCpf("11144477735");
        gerente.setDataNascimento(LocalDate.of(2000, 1, 1));
        gerente.setSenha(passwordEncoder.encode(senha));
        gerente.setRole(Role.GERENTE);
        gerente.setAtivo(true);
        usuarioRepository.save(gerente);
    }
}