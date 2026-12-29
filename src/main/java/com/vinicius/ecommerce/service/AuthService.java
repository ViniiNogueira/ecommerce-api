package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.config.TokenProvider;
import com.vinicius.ecommerce.dto.request.LoginRequest;
import com.vinicius.ecommerce.dto.request.UsuarioRequest;
import com.vinicius.ecommerce.dto.response.TokenResponse;
import com.vinicius.ecommerce.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;

    @Value("${api.security.jwt.expiration-ms}")
    private long expirationTime;

    public Usuario registraUsuario(UsuarioRequest dto) {
        return usuarioService.criar(dto); // utilizando o proprio dto ja criado, pois ele ja tinha a senha
    }



    public TokenResponse login( LoginRequest dto) {
        try {
            Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dto.email() , dto.senha()));
            String token = tokenProvider.gerarToken(auth);

            return new TokenResponse(token,expirationTime);
            /*
            authenticationManager.authenticate -> UserDetailsServiceImpl vai buscar o usuario pelo email, ai o PasswordEncoder.matches compara a senha digitada com o hash salvo usuário
            e cospe o token
            caso o UserDetails ou a senha n sejam encotrados ele vai lancar a Exception (os catch)
             */
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Credenciais invalidas");
        } catch (Exception e) {
            throw new RuntimeException("Erro ao realizar o login");
        }
    }

}
