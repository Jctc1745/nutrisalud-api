package com.nutrisalud.api.dto;

import java.time.LocalDateTime;
import com.nutrisalud.api.entity.Usuario;

public record UsuarioResponse(Long id, String username, String nombreCompleto,
                              String rol, boolean activo, LocalDateTime fechaCreacion) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombreCompleto(),
                u.getRol().name(), u.isActivo(), u.getFechaCreacion());
    }
}