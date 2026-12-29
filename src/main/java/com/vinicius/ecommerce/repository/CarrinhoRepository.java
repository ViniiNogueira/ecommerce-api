package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Carrinho;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CarrinhoRepository extends JpaRepository<Carrinho, Long> {
    @Query("select distinct c from Carrinho c left join fetch c.itens i left join fetch i.produto "
            + "where c.usuario.id = :usuarioId")
    Optional<Carrinho> buscarComItensEProdutosPorUsuarioId(@Param("usuarioId") Long usuarioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Carrinho c where c.usuario.id = :usuarioId")
    Optional<Carrinho> buscarParaCheckout(Long usuarioId);
}