package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.UsuarioRequest;
import com.vinicius.ecommerce.dto.request.UsuarioUpdateRequest;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.InvalidPasswordException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import com.vinicius.ecommerce.repository.PedidoRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PedidoRepository pedidoRepository;

    @Transactional
    public Usuario criar(UsuarioRequest request) {
        validarBytesSenha(request.senha());
        String cpf = normalizarCpf(request.cpf());
        String email = normalizarEmail(request.email());
        validarUnicos(cpf, email, null);

/*      por ser um optional ele nao vai retornar null nunca
 *    que representa um valor presente ou ausente, evitando NullPointerException
 *
 *     if (usuarioRepository.findByEmail(email) != null) {
 *          throw new IllegalArgumentException("email ja possui conta!");
 *       }
 */

        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new BusinessException("E-mail já possui conta!");
        }

        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        usuario.setNome(normalizarNome(request.nome()));
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setDataNascimento(request.dataNascimento());
        usuario.setRole(Role.CLIENTE);
        usuario.setAtivo(true);
        return usuarioRepository.save(usuario);
    }

    public Page<Usuario> listar(Pageable pageable) { return usuarioRepository.findAllByAtivoTrue(pageable); }

    public Usuario buscar(Long id) { return encontrarAtivo(id); }

    @Transactional
    public Usuario atualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = encontrarAtivo(id);
        if (request.nome() != null && !request.nome().isBlank()) {
            usuario.setNome(normalizarNome(request.nome()));
        }
        if (request.email() != null && !request.email().isBlank()) {
            String email = normalizarEmail(request.email());
            if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new BusinessException("Já existe usuário com esse email");
            }
            usuario.setEmail(email);
        }
        if (request.dataNascimento() != null) {
            usuario.setDataNascimento(request.dataNascimento());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void desativar(Long id) {
        Usuario usuario = encontrarAtivo(id);
        if (pedidoRepository.existsByUsuarioIdAndStatusIn(id, java.util.List.of(
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.PREPARANDO, StatusPedido.EM_ENTREGA))) {
            throw new BusinessException("Usuário possui pedido em andamento e não pode ser desativado");
        }
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    private Usuario encontrarAtivo(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + id));

        // caso o ID exista, mas esteja como inativo
        if (!usuario.isAtivo()) throw new ResourceNotFoundException("Usuário não encontrado: " + id);
        return usuario;
    }

    private void validarUnicos(String cpf, String email, Long id) {
        boolean cpfExiste = id == null ? usuarioRepository.existsByCpf(cpf)
                : usuarioRepository.existsByCpfAndIdNot(cpf, id);
        if (cpfExiste) throw new BusinessException("CPF já cadastrado");
        boolean emailExiste = id == null ? usuarioRepository.existsByEmailIgnoreCase(email)
                : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (emailExiste) throw new BusinessException("Email já cadastrado");
    }

    private void validarBytesSenha(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException("Senha excede 72 bytes em UTF-8");
        }
    }

    private String normalizarCpf(String cpf) { return cpf.replaceAll("\\D", ""); }
    private String normalizarEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private String normalizarNome(String nome) { return nome.trim().replaceAll("\\s+", " "); }
}
