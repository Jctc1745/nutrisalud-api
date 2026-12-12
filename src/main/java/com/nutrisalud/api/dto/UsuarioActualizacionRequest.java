package com.nutrisalud.api.dto;

import com.nutrisalud.api.enums.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioActualizacionRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "Maximo 120 caracteres")
        String nombreCompleto,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        // opcional: si viene vacia, la contrasena no cambia
        @Pattern(regexp = "^$|^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                 message = "La contrasena debe tener de 8 a 72 caracteres, con letras y numeros")
        String password) {
}