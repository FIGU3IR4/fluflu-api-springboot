package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "dono_pet")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DonoPet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(name = "data_nas")
    private LocalDate dataNas;

    // Senha armazenada como hash BCrypt
    @Column(nullable = false)
    private String senha;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    // Um dono pode ter vários pets (bidirecional)
    @OneToMany(mappedBy = "donoPet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Pet> pets;
}
