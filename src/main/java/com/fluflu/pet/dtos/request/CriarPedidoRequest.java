package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CriarPedidoRequest(
    @NotNull Long donoPetId,
    @NotNull Long clinicaId,
    @NotEmpty List<ItemPedidoRequest> itens
) {}
