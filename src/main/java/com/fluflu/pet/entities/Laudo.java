package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "laudo")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Laudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name = "prescricao_medica", columnDefinition = "TEXT")
    private String prescricaoMedica;

    private LocalDate dataEmissao;

    // 1:1 com Agendamento — este lado detém o FK
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agendamento_id", nullable = false, unique = true)
    private Agendamento agendamento;
}
