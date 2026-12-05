
package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record ImcCorreccionRequest(

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "20.0", message = "El peso minimo es 20 kg")
        @DecimalMax(value = "300.0", message = "El peso maximo es 300 kg")
        @Digits(integer = 3, fraction = 2, message = "Maximo 2 decimales")
        BigDecimal pesoKg,

        @NotNull(message = "La talla es obligatoria")
        @DecimalMin(value = "0.50", message = "La talla minima es 0.50 m")
        @DecimalMax(value = "2.50", message = "La talla maxima es 2.50 m")
        @Digits(integer = 1, fraction = 2, message = "Maximo 2 decimales")
        BigDecimal tallaM) {
}
