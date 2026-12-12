package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record IndicadoresResponse(
        String empresa,
        long trabajadoresEvaluados,
        long trabajadoresConImc,
        long trabajadoresConSalto,
        BigDecimal promedioImc,
        BigDecimal promedioAlturaSaltoCm,
        BigDecimal promedioPotenciaW,
        List<ConteoClasificacion> distribucionImc) {
}