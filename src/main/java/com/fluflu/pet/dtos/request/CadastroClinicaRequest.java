package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroClinicaRequest(
    @NotBlank String nome,
    @NotBlank @Size(min = 14, max = 14) String cnpj,
    String contato,
    String endereco,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 6) String senha
) {}
