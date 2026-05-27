package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CadastroServicoRequest(
    @NotBlank String nome,
    String descricao,
    @NotNull @DecimalMin("0.01") BigDecimal preco,
    String duracaoEstimada,
    @NotNull Long clinicaId
) {}
