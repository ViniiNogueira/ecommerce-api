package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.UsuarioRequest;
import com.vinicius.ecommerce.dto.request.UsuarioUpdateRequest;
import com.vinicius.ecommerce.dto.response.UsuarioResponse;
import com.vinicius.ecommerce.service.UsuarioService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@PreAuthorize("#id == authentication.principal.id or hasRole('GERENTE')")
@Tag(name = "Usuários")
public class UsuarioController {
    private final UsuarioService usuarioService;

    @PreAuthorize("hasRole('GERENTE')")
    @PostMapping
    @Operation(summary = "Cadastrar cliente")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse response = UsuarioResponse.from(usuarioService.criar(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PreAuthorize("hasRole('GERENTE')") // método vence a classe na ordem de prioridade
    @GetMapping
    @Operation(summary = "Listar usuários ativos")
    public Page<UsuarioResponse> listar(@ParameterObject Pageable pageable) {
        return usuarioService.listar(pageable).map(UsuarioResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return UsuarioResponse.from(usuarioService.buscar(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar usuário parcialmente")
    public UsuarioResponse atualizar(@PathVariable Long id,
                                     @Valid @RequestBody UsuarioUpdateRequest request) {
        return UsuarioResponse.from(usuarioService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar usuário")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        usuarioService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
