package com.nutrisalud.api.dto;

import com.nutrisalud.api.enums.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "^[a-zA-Z0-9._]{4,50}$",
                 message = "Usuario de 4 a 50 caracteres: letras, numeros, punto o guion bajo")
        String username,

        @NotBlank(message = "La contrasena es obligatoria")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                 message = "La contrasena debe tener de 8 a 72 caracteres, con letras y numeros")
        String password,

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "Maximo 120 caracteres")
        String nombreCompleto,

        @NotNull(message = "El rol es obligatorio")
        Rol rol) {
}