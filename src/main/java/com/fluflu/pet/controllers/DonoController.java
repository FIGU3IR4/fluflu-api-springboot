package com.fluflu.pet.controllers;

import com.fluflu.pet.dtos.request.CadastroDonoRequest;
import com.fluflu.pet.dtos.request.CadastroPetRequest;
import com.fluflu.pet.entities.DonoPet;
import com.fluflu.pet.entities.Pet;
import com.fluflu.pet.services.DonoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de Donos de Pet.
 *
 * Rotas públicas:  POST /donos/cadastro
 * Rotas protegidas: demais (exigem JWT)
 */
@RestController
@RequestMapping("/donos")
@RequiredArgsConstructor
public class DonoController {

    private final DonoService donoService;

    /**
     * POST /donos/cadastro — Público (sem autenticação).
     * Cria um novo dono de pet no sistema.
     */
    @PostMapping("/cadastro")
    public ResponseEntity<DonoPet> cadastrar(@Valid @RequestBody CadastroDonoRequest request) {
        DonoPet dono = donoService.cadastrarDono(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dono);
    }

    /**
     * POST /donos/pets — Exige JWT com ROLE_DONO.
     * Cadastra um pet vinculado a um dono existente.
     */
    @PostMapping("/pets")
    public ResponseEntity<Pet> cadastrarPet(@Valid @RequestBody CadastroPetRequest request) {
        Pet pet = donoService.cadastrarPet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pet);
    }

    /**
     * GET /donos/{id}/pets — Exige JWT.
     * Lista todos os pets de um dono específico.
     */
    @GetMapping("/{id}/pets")
    public ResponseEntity<List<Pet>> listarPets(@PathVariable Long id) {
        return ResponseEntity.ok(donoService.listarPetsDoDono(id));
    }
}
