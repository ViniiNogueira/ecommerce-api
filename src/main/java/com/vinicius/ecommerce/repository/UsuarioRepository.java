package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByCpf(String cpf);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCpfAndIdNot(String cpf, Long id);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    Page<Usuario> findAllByAtivoTrue(Pageable pageable);
}
