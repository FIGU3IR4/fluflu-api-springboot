package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "veterinario")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Veterinario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(unique = true, length = 11)
    private String cpf;

    private String especialidade;

    // Muitos veterinários pertencem a uma clínica
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinica_id", nullable = false)
    private ClinicaVeterinaria clinica;
}
