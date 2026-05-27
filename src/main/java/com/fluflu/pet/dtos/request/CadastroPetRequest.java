package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastroPetRequest(
    @NotBlank String nome,
    String raca,
    Double peso,
    String cor,
    @NotNull Long donoPetId
) {}
