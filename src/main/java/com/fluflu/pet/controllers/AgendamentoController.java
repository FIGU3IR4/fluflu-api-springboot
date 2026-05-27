package com.fluflu.pet.controllers;

import com.fluflu.pet.dtos.request.CriarAgendamentoRequest;
import com.fluflu.pet.dtos.response.AgendamentoResponse;
import com.fluflu.pet.entities.Agendamento;
import com.fluflu.pet.services.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de Agendamentos.
 *
 * Criar e listar agendamentos exige ROLE_DONO.
 * Atualizar status é operação da clínica (ROLE_CLINICA).
 */
@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    /**
     * POST /agendamentos
     *
     * Body de exemplo:
     * {
     *   "petId": 1,
     *   "veterinarioId": 2,
     *   "servicoId": 3,
     *   "horario": "2025-07-15T14:00:00",
     *   "sala": "Sala 1"
     * }
     *
     * Retorna o agendamento criado com id, status "AGENDADO" e dados resumidos.
     */
    @PostMapping
    @PreAuthorize("hasRole('DONO')")
    public ResponseEntity<AgendamentoResponse> criar(@Valid @RequestBody CriarAgendamentoRequest request) {
        AgendamentoResponse response = agendamentoService.criarAgendamento(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** GET /agendamentos/{id} — Busca um agendamento por ID. */
    @GetMapping("/{id}")
    public ResponseEntity<AgendamentoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(agendamentoService.buscarPorId(id));
    }

    /** GET /agendamentos/pet/{petId} — Lista agendamentos de um pet específico. */
    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<AgendamentoResponse>> listarPorPet(@PathVariable Long petId) {
        return ResponseEntity.ok(agendamentoService.listarPorPet(petId));
    }

    /**
     * PATCH /agendamentos/{id}/status?novoStatus=CONFIRMADO
     * Exige ROLE_CLINICA — apenas a clínica confirma/cancela consultas.
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('CLINICA')")
    public ResponseEntity<AgendamentoResponse> atualizarStatus(
            @PathVariable Long id,
            @RequestParam Agendamento.Status novoStatus) {
        return ResponseEntity.ok(agendamentoService.atualizarStatus(id, novoStatus));
    }
}
