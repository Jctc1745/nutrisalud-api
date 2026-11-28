package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record SaltoRequest(
        @NotNull(message = "El trabajador es obligatorio")
        Long trabajadorId,

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "20.0", message = "El peso minimo es 20 kg")
        @DecimalMax(value = "300.0", message = "El peso maximo es 300 kg")
        @Digits(integer = 3, fraction = 2, message = "Maximo 2 decimales")
        BigDecimal pesoKg,

        @NotNull(message = "El alcance de pie es obligatorio")
        @DecimalMin(value = "100.0", message = "El alcance minimo es 100 cm")
        @DecimalMax(value = "350.0", message = "El alcance maximo es 350 cm")
        @Digits(integer = 3, fraction = 1, message = "Maximo 1 decimal")
        BigDecimal alcancePieCm,

        @NotNull(message = "El alcance en salto es obligatorio")
        @DecimalMin(value = "100.0", message = "El alcance minimo es 100 cm")
        @DecimalMax(value = "350.0", message = "El alcance maximo es 350 cm")
        @Digits(integer = 3, fraction = 1, message = "Maximo 1 decimal")
        BigDecimal alcanceSaltoCm) {
}