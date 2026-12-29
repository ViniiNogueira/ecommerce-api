package com.vinicius.ecommerce.controller;

import com.vinicius.ecommerce.dto.request.PedidoRequest;
import com.vinicius.ecommerce.dto.response.PedidoResponse;
import com.vinicius.ecommerce.dto.response.PedidoResumoResponse;
import com.vinicius.ecommerce.service.PedidoService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/pedidos")
@RequiredArgsConstructor
@PreAuthorize("#usuarioId == authentication.principal.id or hasRole('GERENTE')")
@Tag(name = "Pedidos")
public class PedidoController {
    private final PedidoService pedidoService;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Finalizar compra")
    public ResponseEntity<PedidoResponse> checkout(@PathVariable Long usuarioId,
                                                   @Valid @RequestBody PedidoRequest request) {
        PedidoResponse response = pedidoService.checkout(usuarioId, request);
        URI location = URI.create("/pedidos/usuario/" + usuarioId + "/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar pedidos do usuário")
    public Page<PedidoResumoResponse> listar(@PathVariable Long usuarioId,
                                             @ParameterObject Pageable pageable) {
        return pedidoService.listarDoUsuario(usuarioId, pageable);
    }

    @GetMapping("/usuario/{usuarioId}/{pedidoId}")
    @Operation(summary = "Buscar pedido do usuário")
    public PedidoResponse buscar(@PathVariable Long usuarioId, @PathVariable Long pedidoId) {
        return pedidoService.buscarDoUsuario(usuarioId, pedidoId);
    }

    @PatchMapping("/usuario/{usuarioId}/{pedidoId}/cancelar")
    @Operation(summary = "Cancelar pedido")
    public ResponseEntity<Void> cancelar(@PathVariable Long usuarioId, @PathVariable Long pedidoId) {
        pedidoService.cancelarDoUsuario(usuarioId, pedidoId);
        return ResponseEntity.noContent().build();
    }
}
