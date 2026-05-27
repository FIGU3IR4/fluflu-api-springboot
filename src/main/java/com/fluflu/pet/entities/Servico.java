package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "servico")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    // Precisão monetária: 10 dígitos no total, 2 decimais
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    private String duracaoEstimada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinica_id", nullable = false)
    private ClinicaVeterinaria clinica;
}
