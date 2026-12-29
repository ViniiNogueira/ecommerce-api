package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.ProdutoRequest;
import com.vinicius.ecommerce.dto.request.ProdutoUpdateRequest;
import com.vinicius.ecommerce.dto.response.ProdutoResponse;
import com.vinicius.ecommerce.service.ProdutoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/produtos")
@RequiredArgsConstructor
@Tag(name = "Produtos")
public class ProdutoController {
    private final ProdutoService produtoService;

    @PreAuthorize("hasRole('GERENTE')")
    @PostMapping
    @Operation(summary = "Criar produto")
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest request) {
        ProdutoResponse response = ProdutoResponse.from(produtoService.criar(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto")
    public ProdutoResponse buscar(@PathVariable Long id) {
        return ProdutoResponse.from(produtoService.buscar(id));
    }

    @PreAuthorize("hasRole('GERENTE')")
    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar parcialmente produto")
    public ProdutoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoUpdateRequest request) {
        return produtoService.atualizarParcial(id, request);
    }

    @GetMapping
    @Operation(summary = "Listar produtos ativos")
    public Page<ProdutoResponse> listar(@RequestParam(required = false) String nome,
                                        @RequestParam(required = false) Long categoriaId,
                                        @RequestParam(required = false) BigDecimal precoMin,
                                        @RequestParam(required = false) BigDecimal precoMax,
                                        @ParameterObject Pageable pageable) {
        return produtoService.listar(nome, categoriaId, precoMin, precoMax, pageable)
                .map(ProdutoResponse::from);
    }

    @PreAuthorize("hasRole('GERENTE')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar produto")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        produtoService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
