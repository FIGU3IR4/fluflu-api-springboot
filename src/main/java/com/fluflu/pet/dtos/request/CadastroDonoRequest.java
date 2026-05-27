package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CadastroDonoRequest(
    @NotBlank String nome,
    LocalDate dataNas,
    @NotBlank @Size(min = 6) String senha,
    @NotBlank String login,
    @NotBlank @Size(min = 11, max = 11) String cpf
) {}
