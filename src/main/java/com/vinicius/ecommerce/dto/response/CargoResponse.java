package com.vinicius.ecommerce.dto.response;

import com.vinicius.ecommerce.entity.Cargo;
import java.math.BigDecimal;

public record CargoResponse(Long id, String nome, BigDecimal salarioBase) {
    public static CargoResponse from(Cargo cargo) {
        return new CargoResponse(cargo.getId(), cargo.getNome(), cargo.getSalarioBase());
    }
}
