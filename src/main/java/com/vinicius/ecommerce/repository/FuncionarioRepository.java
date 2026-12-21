package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Funcionario;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    boolean existsByUsuarioId(Long usuarioId);
    boolean existsByCargoId(Long cargoId);

    @EntityGraph(attributePaths = {"usuario", "cargo"})
    Optional<Funcionario> findWithUsuarioAndCargoById(Long id);

    @EntityGraph(attributePaths = {"usuario", "cargo"})
    Optional<Funcionario> findWithUsuarioAndCargoByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "cargo"})
    Page<Funcionario> findAllByOrderByIdAsc(Pageable pageable);
}
