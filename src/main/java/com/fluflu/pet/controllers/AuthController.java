package com.fluflu.pet.controllers;

import com.fluflu.pet.dtos.request.LoginClinicaRequest;
import com.fluflu.pet.dtos.request.LoginDonoRequest;
import com.fluflu.pet.dtos.response.TokenResponse;
import com.fluflu.pet.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller de autenticação.
 * Dois endpoints distintos para os dois tipos de usuário do sistema.
 * Ambos são públicos (sem autenticação) — configurado no SecurityConfig.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /auth/dono/login
     * Body: { "login": "joao123", "senha": "minhasenha" }
     * Retorna: { "token": "eyJ...", "tipo": "Bearer", "role": "ROLE_DONO" }
     */
    @PostMapping("/dono/login")
    public ResponseEntity<TokenResponse> loginDono(@Valid @RequestBody LoginDonoRequest request) {
        return ResponseEntity.ok(authService.loginDono(request));
    }

    /**
     * POST /auth/clinica/login
     * Body: { "email": "clinica@email.com", "senha": "minhasenha" }
     * Retorna: { "token": "eyJ...", "tipo": "Bearer", "role": "ROLE_CLINICA" }
     */
    @PostMapping("/clinica/login")
    public ResponseEntity<TokenResponse> loginClinica(@Valid @RequestBody LoginClinicaRequest request) {
        return ResponseEntity.ok(authService.loginClinica(request));
    }
}
