package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.ItemCarrinhoRequest;
import com.vinicius.ecommerce.dto.request.ItemCarrinhoUpdateRequest;
import com.vinicius.ecommerce.dto.response.CarrinhoResponse;
import com.vinicius.ecommerce.service.CarrinhoService;
import jakarta.validation.Valid;
import java.net.URI;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/carrinhos")
@RequiredArgsConstructor
@PreAuthorize(" #usuarioId == authentication.principal.id or hasRole('GERENTE')")
@Tag(name = "Carrinhos")
public class CarrinhoController {
    private final CarrinhoService carrinhoService;

    @GetMapping("/{usuarioId}")
    @Operation(summary = "Buscar carrinho")
    public CarrinhoResponse buscar(@PathVariable Long usuarioId) {
        return carrinhoService.buscar(usuarioId);
    }

    @PostMapping("/{usuarioId}/itens")
    @Operation(summary = "Adicionar item ao carrinho")
    public ResponseEntity<CarrinhoResponse> adicionarItem(@PathVariable Long usuarioId,
                                                           @Valid @RequestBody ItemCarrinhoRequest request) {
        CarrinhoResponse response = carrinhoService.adicionarItem(usuarioId, request);
        return ResponseEntity.created(URI.create("/carrinhos/" + usuarioId)).body(response);
    }

    @PatchMapping("/{usuarioId}/itens/{produtoId}")
    @Operation(summary = "Atualizar item do carrinho")
    public CarrinhoResponse atualizarItem(@PathVariable Long usuarioId, @PathVariable Long produtoId,
                                          @Valid @RequestBody ItemCarrinhoUpdateRequest request) {
        return carrinhoService.atualizarItem(usuarioId, produtoId, request);
    }

    @DeleteMapping("/{usuarioId}/itens/{produtoId}")
    @Operation(summary = "Remover item do carrinho")
    public ResponseEntity<Void> removerItem(@PathVariable Long usuarioId, @PathVariable Long produtoId) {
        carrinhoService.removerItem(usuarioId, produtoId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{usuarioId}")
    @Operation(summary = "Esvaziar carrinho")
    public ResponseEntity<Void> esvaziar(@PathVariable Long usuarioId) {
        carrinhoService.esvaziar(usuarioId);
        return ResponseEntity.noContent().build();
    }
}
