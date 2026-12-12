package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ComparacionItem(String trabajador, String dni, LocalDateTime fecha,
                              BigDecimal valor, String detalle, boolean riesgo) {
}