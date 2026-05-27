package com.fluflu.pet.controllers;

import com.fluflu.pet.dtos.request.CriarPedidoRequest;
import com.fluflu.pet.dtos.response.PedidoResponse;
import com.fluflu.pet.services.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de Pedidos (compra de produtos).
 *
 * Apenas donos de pet podem criar e visualizar pedidos (ROLE_DONO).
 */
@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    /**
     * POST /pedidos
     *
     * Cria um carrinho/pedido de compra.
     * O valor_total é calculado automaticamente no Service.
     *
     * Body de exemplo:
     * {
     *   "donoPetId": 1,
     *   "clinicaId": 2,
     *   "itens": [
     *     { "produtoId": 10, "quantidade": 2 },
     *     { "produtoId": 11, "quantidade": 1 }
     *   ]
     * }
     *
     * Retorna o pedido com valor_total calculado e snapshot dos preços unitários.
     */
    @PostMapping
    @PreAuthorize("hasRole('DONO')")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody CriarPedidoRequest request) {
        PedidoResponse response = pedidoService.criarPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /pedidos/{id}
     * Busca um pedido por ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DONO')")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    /**
     * GET /pedidos/dono/{donoId}
     * Lista todos os pedidos de um dono específico.
     */
    @GetMapping("/dono/{donoId}")
    @PreAuthorize("hasRole('DONO')")
    public ResponseEntity<List<PedidoResponse>> listarPorDono(@PathVariable Long donoId) {
        return ResponseEntity.ok(pedidoService.listarPorDono(donoId));
    }
}
