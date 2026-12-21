package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.entity.Pedido;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.dto.response.PedidoResumoResponse;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    boolean existsByUsuarioIdAndStatusIn(Long usuarioId, Collection<StatusPedido> statuses);

    @Query(value = "select new com.vinicius.ecommerce.dto.response.PedidoResumoResponse(" 
            + "p.id, p.usuario.id, p.usuario.nome, p.dataHora, p.status, p.formaPagamento, "
            + "e.id, eu.nome, "
            + "sum(i.precoUnitario * i.quantidade)) from Pedido p join p.itens i "
            + "left join p.entregador e left join e.usuario eu "
            + "where p.usuario.id = :usuarioId group by p.id, p.usuario.id, p.usuario.nome, "
            + "p.dataHora, p.status, p.formaPagamento, e.id, eu.nome order by p.dataHora desc",
            countQuery = "select count(p) from Pedido p where p.usuario.id = :usuarioId")
    Page<PedidoResumoResponse> buscarResumosDoUsuario(@Param("usuarioId") Long usuarioId, Pageable pageable);

    @Query(value = "select new com.vinicius.ecommerce.dto.response.PedidoResumoResponse(" 
            + "p.id, p.usuario.id, p.usuario.nome, p.dataHora, p.status, p.formaPagamento, "
            + "e.id, eu.nome, "
            + "sum(i.precoUnitario * i.quantidade)) from Pedido p join p.itens i "
            + "left join p.entregador e left join e.usuario eu "
            + "group by p.id, p.usuario.id, p.usuario.nome, p.dataHora, p.status, p.formaPagamento, e.id, eu.nome "
            + "order by p.dataHora desc",
            countQuery = "select count(p) from Pedido p")
    Page<PedidoResumoResponse> buscarTodosResumos(Pageable pageable);

    @Query("select distinct p from Pedido p join fetch p.usuario left join fetch p.itens i "
            + "left join fetch i.produto left join fetch p.entregador e left join fetch e.usuario "
            + "where p.id = :pedidoId and p.usuario.id = :usuarioId")
    Optional<Pedido> buscarDetalhadoDoUsuario(@Param("usuarioId") Long usuarioId,
                                               @Param("pedidoId") Long pedidoId);

    @Query("select distinct p from Pedido p join fetch p.usuario left join fetch p.itens i "
            + "left join fetch i.produto left join fetch p.entregador e left join fetch e.usuario "
            + "where p.id = :pedidoId")
    Optional<Pedido> buscarDetalhadoPorId(@Param("pedidoId") Long pedidoId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Pedido p set p.status = :novoStatus where p.id = :pedidoId and p.status = :statusAtual")
    int atualizarStatusSeAtual(@Param("pedidoId") Long pedidoId,
                               @Param("statusAtual") StatusPedido statusAtual,
                               @Param("novoStatus") StatusPedido novoStatus);
}
