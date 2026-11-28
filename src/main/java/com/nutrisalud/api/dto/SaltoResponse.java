package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaltoResponse(
        Long id,
        Long trabajadorId,
        String trabajador,
        String dni,
        BigDecimal pesoKg,
        BigDecimal alcancePieCm,
        BigDecimal alcanceSaltoCm,
        BigDecimal alturaSaltoCm,
        BigDecimal indicadorRendimientoW,
        LocalDateTime fechaEvaluacion) {
}