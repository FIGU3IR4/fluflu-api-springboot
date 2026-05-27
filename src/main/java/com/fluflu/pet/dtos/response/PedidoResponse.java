package com.fluflu.pet.dtos.response;

import com.fluflu.pet.entities.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
    Long id,
    LocalDateTime dataPedido,
    BigDecimal valorTotal,
    Long donoPetId,
    Long clinicaId,
    List<ItemPedidoResponse> itens
) {
    public static PedidoResponse from(Pedido p) {
        return new PedidoResponse(
            p.getId(),
            p.getDataPedido(),
            p.getValorTotal(),
            p.getDonoPet().getId(),
            p.getClinica().getId(),
            p.getItens().stream().map(ItemPedidoResponse::from).toList()
        );
    }
}
