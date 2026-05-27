package com.fluflu.pet.services;

import com.fluflu.pet.config.security.JwtUtil;
import com.fluflu.pet.dtos.request.LoginClinicaRequest;
import com.fluflu.pet.dtos.request.LoginDonoRequest;
import com.fluflu.pet.dtos.response.TokenResponse;
import com.fluflu.pet.repositories.ClinicaVeterinariaRepository;
import com.fluflu.pet.repositories.DonoPetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Serviço de autenticação dual: trata login de Donos e de Clínicas separadamente.
 * Em vez de um UserDetailsService único, temos duas fontes de autenticação distintas.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final DonoPetRepository donoPetRepository;
    private final ClinicaVeterinariaRepository clinicaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Autentica um Dono de Pet pelo login + senha.
     * @return JWT com ROLE_DONO
     */
    public TokenResponse loginDono(LoginDonoRequest request) {
        // 1. Busca o dono pelo login
        var dono = donoPetRepository.findByLogin(request.login())
                .orElseThrow(() -> new IllegalArgumentException("Login ou senha inválidos"));

        // 2. Compara a senha fornecida com o hash armazenado
        if (!passwordEncoder.matches(request.senha(), dono.getSenha())) {
            throw new IllegalArgumentException("Login ou senha inválidos");
        }

        // 3. Gera o token com o login como subject e a role
        String token = jwtUtil.generateToken(dono.getLogin(), "ROLE_DONO");
        return new TokenResponse(token, "ROLE_DONO");
    }

    /**
     * Autentica uma Clínica Veterinária pelo email + senha.
     * @return JWT com ROLE_CLINICA
     */
    public TokenResponse loginClinica(LoginClinicaRequest request) {
        var clinica = clinicaRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Email ou senha inválidos"));

        if (!passwordEncoder.matches(request.senha(), clinica.getSenha())) {
            throw new IllegalArgumentException("Email ou senha inválidos");
        }

        String token = jwtUtil.generateToken(clinica.getEmail(), "ROLE_CLINICA");
        return new TokenResponse(token, "ROLE_CLINICA");
    }
}
