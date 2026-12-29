package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.EnderecoRequest;
import com.vinicius.ecommerce.dto.request.EnderecoUpdateRequest;
import com.vinicius.ecommerce.dto.response.EnderecoResponse;
import com.vinicius.ecommerce.service.EnderecoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/usuarios/{usuarioId}/enderecos")
@RequiredArgsConstructor
@PreAuthorize(" #usuarioId == authentication.principal.id or hasRole('GERENTE')")
@Tag(name = "Endereços")
public class EnderecoController {
    private final EnderecoService enderecoService;

    @PostMapping
    @Operation(summary = "Cadastrar endereço")
    public ResponseEntity<EnderecoResponse> cadastrar(@PathVariable Long usuarioId,
                                                       @Valid @RequestBody EnderecoRequest request) {
        EnderecoResponse response = enderecoService.cadastrar(usuarioId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar endereços ativos")
    public List<EnderecoResponse> listar(@PathVariable Long usuarioId) {
        return enderecoService.listar(usuarioId);
    }

    @GetMapping("/{enderecoId}")
    @Operation(summary = "Buscar endereço")
    public EnderecoResponse buscar(@PathVariable Long usuarioId, @PathVariable Long enderecoId) {
        return enderecoService.buscar(usuarioId, enderecoId);
    }

    @PatchMapping("/{enderecoId}")
    @Operation(summary = "Atualizar endereço parcialmente")
    public EnderecoResponse atualizar(@PathVariable Long usuarioId, @PathVariable Long enderecoId,
                                      @Valid @RequestBody EnderecoUpdateRequest request) {
        return enderecoService.atualizar(usuarioId, enderecoId, request);
    }

    @DeleteMapping("/{enderecoId}")
    @Operation(summary = "Desativar endereço")
    public ResponseEntity<Void> desativar(@PathVariable Long usuarioId, @PathVariable Long enderecoId) {
        enderecoService.desativar(usuarioId, enderecoId);
        return ResponseEntity.noContent().build();
    }
}
