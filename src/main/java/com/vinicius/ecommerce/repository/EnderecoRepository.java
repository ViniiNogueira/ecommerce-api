package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Endereco;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnderecoRepository extends JpaRepository<Endereco, Long> {
    List<Endereco> findAllByUsuarioIdAndAtivoTrueOrderByIdAsc(Long usuarioId);

    boolean existsByUsuarioIdAndAtivoTrue(Long usuarioId);

    List<Endereco> findAllByUsuarioIdAndAtivoTrueAndPrincipalTrueOrderByIdAsc(Long usuarioId);

    @EntityGraph(attributePaths = "usuario")
    Optional<Endereco> findByIdAndUsuarioIdAndAtivoTrue(Long id, Long usuarioId);
}
