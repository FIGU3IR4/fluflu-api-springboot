package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CadastroProdutoRequest(
    @NotBlank String nome,
    @NotNull @DecimalMin("0.01") BigDecimal preco,
    @Min(0) Integer quantidadeEst,
    @NotNull Long clinicaId
) {}
