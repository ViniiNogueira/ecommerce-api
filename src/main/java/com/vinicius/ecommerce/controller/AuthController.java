package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.LoginRequest;
import com.vinicius.ecommerce.dto.request.UsuarioRequest;
import com.vinicius.ecommerce.dto.response.TokenResponse;
import com.vinicius.ecommerce.dto.response.UsuarioResponse;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> register (@Valid @RequestBody UsuarioRequest dto) throws  Exception {
        Usuario usuario = authService.registraUsuario(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioResponse.from(usuario));
    }


    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest dto) {
        return ResponseEntity.ok(authService.login(dto));
    }
}
