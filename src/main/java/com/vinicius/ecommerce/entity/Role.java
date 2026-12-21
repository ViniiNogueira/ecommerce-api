package com.vinicius.ecommerce.entity;

/*
 * spring security - mantive em enum pois nao via a necessidade de criar mais uma classe e mudar o projeto com isso
 * ele é um projeto pequeno q n vejo mais necessidade de colocar mais papeis nele
 */

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum Role {
    CLIENTE,
    GERENTE,
    ENTREGADOR;

// para transformar em algo que o spring security entende
// SimpleGrantedAuthority -> É um objeto que representa uma permissão/autoridade do usuário para o Spring Security.
    public GrantedAuthority toAuthority() {
        return new SimpleGrantedAuthority("ROLE_" + this.name());
    }
}
