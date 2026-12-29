package com.vinicius.ecommerce.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class TokenProvider {

    @Value("${api.security.token.secret}")
    private String secretKey;

    @Value("${api.security.jwt.expiration-ms}")
    private long expirationTime;


    // gerar um token
    public String gerarToken(Authentication authentication) {
        UserDetails user = (UserDetails) authentication.getPrincipal();

        return buildToken(user.getUsername());
    }

    // pega o username  (identificador unico -> email)
    private String buildToken(String username) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expirationTime); // aq calcla o tempo de agora e adiciona o tempo de expirar que foi definido

        return Jwts.builder()
                .subject(username) // subject guarda o identificador principal do token (só o email ta bom por agora)
                .issuedAt(agora) // quando foi gerado
                .expiration(expiracao) //  quando o token vai expirar
                .signWith(signaturekey())
                .compact(); // finaliza
    }

    /*
     * getBytes vai transformar a string em Bytes
     * Para usar HS256, a chave precisa ter pelo menos 256 bits  (32 bytes)
     *
     * dependendo do tamanho da senha o algoritmo vai ser diferente
     * */
    private SecretKey signaturekey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // validar
    public boolean isValidToken(String token) {
        try {
            parseToken(token); // se for valido vai retorar true
            return true;
        }catch (Exception e) {
            return false; // se retornar alguma excecao vai retornar false
        }
    }

    private Claims parseToken(String token) {
        // validar a assinatura e expiracao
        return Jwts.parser()
                .verifyWith(signaturekey()) // verifica com a chave
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // extrair info do token
    public String getSubject(String token) {
        return parseToken(token).getSubject();
    }

}