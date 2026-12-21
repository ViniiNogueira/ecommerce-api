package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Cargo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargoRepository extends JpaRepository<Cargo, Long> {
    boolean existsByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
    Page<Cargo> findAllByOrderByNomeAsc(Pageable pageable);
}
