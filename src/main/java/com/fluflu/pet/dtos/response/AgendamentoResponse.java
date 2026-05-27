package com.fluflu.pet.dtos.response;

import com.fluflu.pet.entities.Agendamento;
import java.time.LocalDateTime;

public record AgendamentoResponse(
    Long id,
    LocalDateTime horario,
    String sala,
    String status,
    Long petId,
    String nomePet,
    Long veterinarioId,
    String nomeVeterinario,
    Long servicoId,
    String nomeServico
) {
    // Factory method: converte entidade para DTO sem expor a entidade JPA na camada HTTP
    public static AgendamentoResponse from(Agendamento a) {
        return new AgendamentoResponse(
            a.getId(), a.getHorario(), a.getSala(),
            a.getStatus().name(),
            a.getPet().getId(), a.getPet().getNome(),
            a.getVeterinario().getId(), a.getVeterinario().getNome(),
            a.getServico().getId(), a.getServico().getNome()
        );
    }
}
