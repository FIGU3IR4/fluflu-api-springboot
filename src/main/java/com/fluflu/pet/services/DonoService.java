package com.fluflu.pet.services;

import com.fluflu.pet.dtos.request.CadastroDonoRequest;
import com.fluflu.pet.dtos.request.CadastroPetRequest;
import com.fluflu.pet.entities.DonoPet;
import com.fluflu.pet.entities.Pet;
import com.fluflu.pet.repositories.DonoPetRepository;
import com.fluflu.pet.repositories.PetRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonoService {

    private final DonoPetRepository donoPetRepository;
    private final PetRepository petRepository;
    private final PasswordEncoder passwordEncoder;

    /** Cadastra um novo dono, verificando duplicidade de login e CPF. */
    @Transactional
    public DonoPet cadastrarDono(CadastroDonoRequest request) {
        // Validações de unicidade antes de persistir
        if (donoPetRepository.existsByLogin(request.login())) {
            throw new IllegalArgumentException("Login '" + request.login() + "' já está em uso.");
        }
        if (donoPetRepository.existsByCpf(request.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        DonoPet dono = DonoPet.builder()
                .nome(request.nome())
                .dataNas(request.dataNas())
                // Hash da senha com BCrypt — NUNCA armazenar em texto plano
                .senha(passwordEncoder.encode(request.senha()))
                .login(request.login())
                .cpf(request.cpf())
                .build();

        return donoPetRepository.save(dono);
    }

    /** Cadastra um pet e vincula ao dono informado. */
    @Transactional
    public Pet cadastrarPet(CadastroPetRequest request) {
        DonoPet dono = donoPetRepository.findById(request.donoPetId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Dono não encontrado com id: " + request.donoPetId()));

        Pet pet = Pet.builder()
                .nome(request.nome())
                .raca(request.raca())
                .peso(request.peso())
                .cor(request.cor())
                .donoPet(dono)
                .build();

        return petRepository.save(pet);
    }

    /** Lista todos os pets de um dono. */
    public List<Pet> listarPetsDoDono(Long donoId) {
        if (!donoPetRepository.existsById(donoId)) {
            throw new EntityNotFoundException("Dono não encontrado com id: " + donoId);
        }
        return petRepository.findByDonoPetId(donoId);
    }
}
