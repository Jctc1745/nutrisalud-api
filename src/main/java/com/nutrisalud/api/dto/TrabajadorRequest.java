package com.nutrisalud.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TrabajadorRequest(
        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 80, message = "Maximo 80 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 80, message = "Maximo 80 caracteres")
        String apellidos,

        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 digitos")
        String dni,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo con formato invalido")
        @Size(max = 120, message = "Maximo 120 caracteres")
        String correo,

        @NotBlank(message = "La empresa es obligatoria")
        @Size(max = 120, message = "Maximo 120 caracteres")
        String empresa) {
}