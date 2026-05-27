package com.fluflu.pet.dtos.request;
import jakarta.validation.constraints.NotBlank;
public record LoginDonoRequest(@NotBlank String login, @NotBlank String senha) {}
