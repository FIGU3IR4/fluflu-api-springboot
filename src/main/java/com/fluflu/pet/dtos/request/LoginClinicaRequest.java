package com.fluflu.pet.dtos.request;
import jakarta.validation.constraints.*;
public record LoginClinicaRequest(@NotBlank @Email String email, @NotBlank String senha) {}
