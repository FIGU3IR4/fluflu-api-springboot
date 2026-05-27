package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastroVeterinarioRequest(
    @NotBlank String nome,
    String cpf,
    String especialidade,
    @NotNull Long clinicaId
) {}
