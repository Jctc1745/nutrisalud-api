package com.nutrisalud.api.dto;

import java.math.BigDecimal;

public record ConteoClasificacion(String clasificacion, long cantidad, BigDecimal porcentaje) {
}