package com.fluflu.pet.config.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Componente responsável por gerar e validar tokens JWT.
 * Toda a lógica de token fica centralizada aqui.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    // Gera a chave HMAC a partir da string de configuração
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Gera um JWT com o subject (login/email) e a role do usuário.
     * @param subject  login do Dono ou email da Clínica
     * @param role     "ROLE_DONO" ou "ROLE_CLINICA"
     */
    public String generateToken(String subject, String role) {
        return Jwts.builder()
                .setSubject(subject)
                .claim("role", role)              // claim customizada com a role
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** Extrai o subject (login/email) do token. */
    public String extractSubject(String token) {
        return parseClaims(token).getSubject();
    }

    /** Extrai a role armazenada no claim customizado. */
    public String extractRole(String token) {
        return (String) parseClaims(token).get("role");
    }

    /** Valida assinatura e expiração do token. */
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Método interno para parsear e validar o token
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
