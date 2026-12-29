package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.StatusPedidoUpdateRequest;
import com.vinicius.ecommerce.dto.response.PedidoResumoResponse;
import com.vinicius.ecommerce.dto.response.ProdutoMaisVendidoResponse;
import com.vinicius.ecommerce.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/gerente/pedidos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('GERENTE')")
@Tag(name = "Gerente - Pedidos")
public class GerentePedidoController {
    private final PedidoService pedidoService;

    @GetMapping
    @Operation(summary = "Listar todos os pedidos")
    public Page<PedidoResumoResponse> listar(@ParameterObject Pageable pageable) {
        return pedidoService.listarTodos(pageable);
    }

    @PatchMapping("/{pedidoId}/status")
    @Operation(summary = "Atualizar status do pedido")
    public ResponseEntity<Void> atualizarStatus(@PathVariable Long pedidoId,
                                                @Valid @RequestBody StatusPedidoUpdateRequest request) {
        pedidoService.atualizarStatusGerente(pedidoId, request.status());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/relatorios/mais-vendidos")
    @Operation(summary = "Listar produtos mais vendidos")
    public List<ProdutoMaisVendidoResponse> maisVendidos(
            @RequestParam(defaultValue = "10") int limite) {
        return pedidoService.maisVendidos(limite);
    }
}
