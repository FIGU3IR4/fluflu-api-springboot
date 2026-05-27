package com.fluflu.pet.dtos.response;

import com.fluflu.pet.entities.ItemPedido;
import java.math.BigDecimal;

public record ItemPedidoResponse(
    Long produtoId,
    String nomeProduto,
    Integer quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal
) {
    public static ItemPedidoResponse from(ItemPedido item) {
        return new ItemPedidoResponse(
            item.getProduto().getId(),
            item.getProduto().getNome(),
            item.getQuantidade(),
            item.getPrecoUnitario(),
            // Subtotal calculado na resposta para conveniência do frontend
            item.getPrecoUnitario().multiply(new BigDecimal(item.getQuantidade()))
        );
    }
}
