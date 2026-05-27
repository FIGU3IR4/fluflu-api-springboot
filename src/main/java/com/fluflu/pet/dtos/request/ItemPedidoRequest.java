package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequest(
    @NotNull Long produtoId,
    @NotNull @Min(1) Integer quantidade
) {}
