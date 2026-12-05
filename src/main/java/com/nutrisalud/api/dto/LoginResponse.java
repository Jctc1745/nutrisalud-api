package com.nutrisalud.api.dto;

public record LoginResponse(
        String token,
        String tipo,
        String username,
        String nombre,
        String rol,
        long expiraEnSegundos) {
}