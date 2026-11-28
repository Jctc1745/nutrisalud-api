package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ImcResponse(
        Long id,
        Long trabajadorId,
        String trabajador,
        String dni,
        BigDecimal pesoKg,
        BigDecimal tallaM,
        BigDecimal imc,
        String clasificacion,
        LocalDateTime fechaEvaluacion) {
}