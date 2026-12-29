package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.CategoriaRequest;
import com.vinicius.ecommerce.dto.response.CategoriaResponse;
import com.vinicius.ecommerce.service.CategoriaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PreAuthorize("hasRole('GERENTE')")
    @PostMapping
    @Operation(summary = "Criar categoria") //@Operation é do Swagger, só documenta, Não muda como o código funciona.
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest request) {
        CategoriaResponse response = CategoriaResponse.from(categoriaService.criar(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar categorias")
    public List<CategoriaResponse> listar() {
        return categoriaService.listar().stream().map(CategoriaResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoria")
    public CategoriaResponse buscar(@PathVariable Long id) {
        return CategoriaResponse.from(categoriaService.buscar(id));
    }

    @PreAuthorize("hasRole('GERENTE')")
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar categoria")
    public CategoriaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return CategoriaResponse.from(categoriaService.atualizar(id, request));
    }

    @PreAuthorize("hasRole('GERENTE')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir categoria")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
