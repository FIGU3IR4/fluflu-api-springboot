package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "agendamento")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Agendamento {

    // Enum para controlar o ciclo de vida da consulta
    public enum Status {
        AGENDADO, CONFIRMADO, EM_ANDAMENTO, CONCLUIDO, CANCELADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime horario;

    private String sala;

    @Enumerated(EnumType.STRING) // Salva o nome do enum ("AGENDADO") em vez do índice
    @Column(nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veterinario_id", nullable = false)
    private Veterinario veterinario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    // 1:1 com Laudo — mapeado pelo lado do Laudo
    @OneToOne(mappedBy = "agendamento", cascade = CascadeType.ALL)
    private Laudo laudo;
}
