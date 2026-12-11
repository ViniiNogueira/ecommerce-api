package com.vinicius.ecommerce.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class ItemPedidoId implements Serializable {
    private Long pedidoId;
    private Long produtoId;

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof ItemPedidoId outro)) return false;
        return Objects.equals(pedidoId, outro.pedidoId) && Objects.equals(produtoId, outro.produtoId);
    }

    @Override
    public int hashCode() { return Objects.hash(pedidoId, produtoId); }
}
