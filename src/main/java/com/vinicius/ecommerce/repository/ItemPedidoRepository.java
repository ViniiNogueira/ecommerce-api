package com.vinicius.ecommerce.repository;

import com.vinicius.ecommerce.dto.response.ProdutoMaisVendidoResponse;
import com.vinicius.ecommerce.entity.ItemPedido;
import com.vinicius.ecommerce.entity.StatusPedido;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, com.vinicius.ecommerce.entity.ItemPedidoId> {
    @Query("select new com.vinicius.ecommerce.dto.response.ProdutoMaisVendidoResponse(" 
            + "i.produto.id, i.produto.nome, sum(i.quantidade), sum(i.precoUnitario * i.quantidade)) "
            + "from ItemPedido i where i.pedido.status <> :cancelado "
            + "group by i.produto.id, i.produto.nome order by sum(i.quantidade) desc")
    List<ProdutoMaisVendidoResponse> maisVendidos(@Param("cancelado") StatusPedido cancelado,
                                                  Pageable pageable);
}
