package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Produto;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    boolean existsByCategoriaId(Long categoriaId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Produto p set p.estoque = p.estoque - :qtd "
            + "where p.id = :id and p.ativo = true and p.estoque >= :qtd")
    int baixarEstoque(@Param("id") Long id, @Param("qtd") int qtd);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Produto p set p.estoque = p.estoque + :qtd where p.id = :id")
    int devolverEstoque(@Param("id") Long id, @Param("qtd") int qtd);

    @Query("""
            select p from Produto p
            where p.ativo = true
              and (:nome is null or lower(p.nome) like lower(concat('%', :nome, '%')))
              and (:categoriaId is null or p.categoria.id = :categoriaId)
              and (:precoMin is null or p.preco >= :precoMin)
              and (:precoMax is null or p.preco <= :precoMax)
            """)
    Page<Produto> buscarAtivos(@Param("nome") String nome,
                               @Param("categoriaId") Long categoriaId,
                               @Param("precoMin") BigDecimal precoMin,
                               @Param("precoMax") BigDecimal precoMax,
                               Pageable pageable);
}
