package com.fluflu.pet.controllers;

import com.fluflu.pet.entities.Laudo;
import com.fluflu.pet.services.LaudoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller de Laudos Médicos.
 *
 * Emissão: exclusiva da clínica (ROLE_CLINICA).
 * Consulta: acessível ao dono do pet (ROLE_DONO) para acompanhar o histórico.
 */
@RestController
@RequestMapping("/laudos")
@RequiredArgsConstructor
public class LaudoController {

    private final LaudoService laudoService;

    /**
     * POST /laudos/agendamento/{agendamentoId}
     * Emite um laudo para um agendamento concluído.
     * Exige ROLE_CLINICA.
     */
    @PostMapping("/agendamento/{agendamentoId}")
    @PreAuthorize("hasRole('CLINICA')")
    public ResponseEntity<Laudo> emitir(
            @PathVariable Long agendamentoId,
            @RequestParam String diagnostico,
            @RequestParam String prescricao) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(laudoService.emitirLaudo(agendamentoId, diagnostico, prescricao));
    }

    /**
     * GET /laudos/agendamento/{agendamentoId}
     * Busca o laudo de um agendamento específico.
     */
    @GetMapping("/agendamento/{agendamentoId}")
    public ResponseEntity<Laudo> buscarPorAgendamento(@PathVariable Long agendamentoId) {
        return ResponseEntity.ok(laudoService.buscarPorAgendamento(agendamentoId));
    }
}
