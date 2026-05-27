package com.fluflu.pet.controllers;

import com.fluflu.pet.dtos.request.*;
import com.fluflu.pet.entities.*;
import com.fluflu.pet.services.ClinicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de Clínica Veterinária.
 *
 * Rotas de leitura são públicas para facilitar a busca de clínicas pelos donos de pet.
 * Rotas de escrita (POST) exigem autenticação com ROLE_CLINICA.
 */
@RestController
@RequestMapping("/clinicas")
@RequiredArgsConstructor
public class ClinicaController {

    private final ClinicaService clinicaService;

    /** POST /clinicas/cadastro — Público. Cadastro da clínica. */
    @PostMapping("/cadastro")
    public ResponseEntity<ClinicaVeterinaria> cadastrar(@Valid @RequestBody CadastroClinicaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicaService.cadastrarClinica(request));
    }

    // -------- Veterinários --------

    /**
     * POST /clinicas/veterinarios — Exige ROLE_CLINICA.
     * @PreAuthorize garante a autorização em nível de método (redundante com SecurityConfig, mas explícito).
     */
    @PostMapping("/veterinarios")
    @PreAuthorize("hasRole('CLINICA')")
    public ResponseEntity<Veterinario> adicionarVeterinario(@Valid @RequestBody CadastroVeterinarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicaService.adicionarVeterinario(request));
    }

    /** GET /clinicas/{id}/veterinarios — Lista veterinários da clínica. */
    @GetMapping("/{id}/veterinarios")
    public ResponseEntity<List<Veterinario>> listarVeterinarios(@PathVariable Long id) {
        return ResponseEntity.ok(clinicaService.listarVeterinarios(id));
    }

    // -------- Serviços --------

    /** POST /clinicas/servicos — Exige ROLE_CLINICA. */
    @PostMapping("/servicos")
    @PreAuthorize("hasRole('CLINICA')")
    public ResponseEntity<Servico> adicionarServico(@Valid @RequestBody CadastroServicoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicaService.adicionarServico(request));
    }

    /** GET /clinicas/{id}/servicos — Lista serviços da clínica. */
    @GetMapping("/{id}/servicos")
    public ResponseEntity<List<Servico>> listarServicos(@PathVariable Long id) {
        return ResponseEntity.ok(clinicaService.listarServicos(id));
    }

    // -------- Produtos --------

    /** POST /clinicas/produtos — Exige ROLE_CLINICA. */
    @PostMapping("/produtos")
    @PreAuthorize("hasRole('CLINICA')")
    public ResponseEntity<Produto> adicionarProduto(@Valid @RequestBody CadastroProdutoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicaService.adicionarProduto(request));
    }

    /** GET /clinicas/{id}/produtos — Lista produtos da clínica. */
    @GetMapping("/{id}/produtos")
    public ResponseEntity<List<Produto>> listarProdutos(@PathVariable Long id) {
        return ResponseEntity.ok(clinicaService.listarProdutos(id));
    }
}
