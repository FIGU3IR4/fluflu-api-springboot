package com.fluflu.pet.dtos.response;
public record TokenResponse(String token, String tipo, String role) {
    public TokenResponse(String token, String role) { this(token, "Bearer", role); }
}
