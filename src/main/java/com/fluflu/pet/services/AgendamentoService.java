package com.fluflu.pet.services;

import com.fluflu.pet.dtos.request.CriarAgendamentoRequest;
import com.fluflu.pet.dtos.response.AgendamentoResponse;
import com.fluflu.pet.entities.*;
import com.fluflu.pet.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de Agendamento.
 * Responsabilidades:
 *  - Validar a existência de Pet, Veterinário e Serviço
 *  - Garantir que o serviço pertence à mesma clínica do veterinário
 *  - Persistir o Agendamento com status inicial AGENDADO
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final PetRepository petRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final ServicoRepository servicoRepository;

    /**
     * Cria um novo agendamento de consulta.
     *
     * Regra de negócio importante: o serviço e o veterinário devem pertencer
     * à mesma clínica, evitando agendamentos inconsistentes.
     */
    @Transactional
    public AgendamentoResponse criarAgendamento(CriarAgendamentoRequest request) {
        log.info("Criando agendamento para pet={}, vet={}, servico={}",
                request.petId(), request.veterinarioId(), request.servicoId());

        // 1. Busca as entidades — lança EntityNotFoundException se alguma não existir
        Pet pet = petRepository.findById(request.petId())
                .orElseThrow(() -> new EntityNotFoundException("Pet não encontrado: " + request.petId()));

        Veterinario veterinario = veterinarioRepository.findById(request.veterinarioId())
                .orElseThrow(() -> new EntityNotFoundException("Veterinário não encontrado: " + request.veterinarioId()));

        Servico servico = servicoRepository.findById(request.servicoId())
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado: " + request.servicoId()));

        // 2. Valida que o serviço e o veterinário são da mesma clínica
        Long clinicaDoVet     = veterinario.getClinica().getId();
        Long clinicaDoServico = servico.getClinica().getId();

        if (!clinicaDoVet.equals(clinicaDoServico)) {
            throw new IllegalArgumentException(
                "O veterinário e o serviço devem pertencer à mesma clínica. " +
                "Veterinário está na clínica " + clinicaDoVet +
                ", serviço está na clínica " + clinicaDoServico);
        }

        // 3. Monta e persiste a entidade
        Agendamento agendamento = Agendamento.builder()
                .horario(request.horario())
                .sala(request.sala())
                .status(Agendamento.Status.AGENDADO) // Status inicial sempre AGENDADO
                .pet(pet)
                .veterinario(veterinario)
                .servico(servico)
                .build();

        agendamento = agendamentoRepository.save(agendamento);
        log.info("Agendamento criado com id={}", agendamento.getId());

        // 4. Converte para DTO de resposta — evita expor entidades JPA diretamente
        return AgendamentoResponse.from(agendamento);
    }

    /** Busca todos os agendamentos de um pet. */
    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarPorPet(Long petId) {
        return agendamentoRepository.findByPetId(petId)
                .stream()
                .map(AgendamentoResponse::from)
                .toList();
    }

    /** Busca agendamento por ID. */
    @Transactional(readOnly = true)
    public AgendamentoResponse buscarPorId(Long id) {
        return agendamentoRepository.findById(id)
                .map(AgendamentoResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado: " + id));
    }

    /**
     * Atualiza o status de um agendamento (ex: de AGENDADO para CANCELADO).
     * Útil para o fluxo de confirmação/cancelamento pela clínica.
     */
    @Transactional
    public AgendamentoResponse atualizarStatus(Long id, Agendamento.Status novoStatus) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado: " + id));

        // Impede reabrir um agendamento já concluído
        if (agendamento.getStatus() == Agendamento.Status.CONCLUIDO && novoStatus == Agendamento.Status.AGENDADO) {
            throw new IllegalArgumentException("Não é possível reagendar uma consulta já concluída.");
        }

        agendamento.setStatus(novoStatus);
        return AgendamentoResponse.from(agendamentoRepository.save(agendamento));
    }
}
