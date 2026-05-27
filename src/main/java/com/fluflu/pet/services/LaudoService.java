package com.fluflu.pet.services;

import com.fluflu.pet.entities.Agendamento;
import com.fluflu.pet.entities.Laudo;
import com.fluflu.pet.repositories.AgendamentoRepository;
import com.fluflu.pet.repositories.LaudoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class LaudoService {

    private final LaudoRepository laudoRepository;
    private final AgendamentoRepository agendamentoRepository;

    /**
     * Emite um laudo médico para um agendamento CONCLUÍDO.
     * Apenas agendamentos com status CONCLUIDO podem ter laudo.
     */
    @Transactional
    public Laudo emitirLaudo(Long agendamentoId, String diagnostico, String prescricao) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado: " + agendamentoId));

        // Regra de negócio: só emite laudo para consulta concluída
        if (agendamento.getStatus() != Agendamento.Status.CONCLUIDO) {
            throw new IllegalArgumentException(
                "Laudo só pode ser emitido para agendamentos com status CONCLUIDO. " +
                "Status atual: " + agendamento.getStatus());
        }

        // Verifica se já existe laudo para este agendamento (1:1)
        if (laudoRepository.existsByAgendamentoId(agendamentoId)) {
            throw new IllegalArgumentException("Já existe um laudo para este agendamento.");
        }

        Laudo laudo = Laudo.builder()
                .diagnostico(diagnostico)
                .prescricaoMedica(prescricao)
                .dataEmissao(LocalDate.now())
                .agendamento(agendamento)
                .build();

        return laudoRepository.save(laudo);
    }

    /** Busca o laudo de um agendamento. */
    @Transactional(readOnly = true)
    public Laudo buscarPorAgendamento(Long agendamentoId) {
        return laudoRepository.findByAgendamentoId(agendamentoId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Laudo não encontrado para o agendamento: " + agendamentoId));
    }
}
