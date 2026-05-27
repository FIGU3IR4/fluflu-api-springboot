package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pet")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String raca;

    private Double peso;

    private String cor;

    // Muitos pets pertencem a um dono (lado do FK)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dono_pet_id", nullable = false)
    private DonoPet donoPet;
}
