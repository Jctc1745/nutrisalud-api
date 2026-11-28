package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.nutrisalud.api.enums.TipoEvaluacion;

public record HistorialItemResponse(
        TipoEvaluacion tipo,
        Long evaluacionId,
        LocalDateTime fecha,
        Long trabajadorId,
        String trabajador,
        String dni,
        String empresa,
        BigDecimal imc,
        String clasificacion,
        BigDecimal alturaSaltoCm,
        BigDecimal indicadorRendimientoW,
        String resumen) {
}