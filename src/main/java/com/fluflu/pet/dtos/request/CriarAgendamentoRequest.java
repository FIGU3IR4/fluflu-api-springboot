package com.fluflu.pet.dtos.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CriarAgendamentoRequest(
    @NotNull Long petId,
    @NotNull Long veterinarioId,
    @NotNull Long servicoId,
    @NotNull @Future LocalDateTime horario,
    String sala
) {}
