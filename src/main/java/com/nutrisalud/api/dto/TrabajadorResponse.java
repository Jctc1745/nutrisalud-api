package com.nutrisalud.api.dto;

import java.time.LocalDateTime;

public record TrabajadorResponse(
        Long id,
        String nombres,
        String apellidos,
        String dni,
        String correo,
        String empresa,
        LocalDateTime fechaRegistro) {
}