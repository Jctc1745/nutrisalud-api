package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PuntoSalto(LocalDateTime fecha, BigDecimal alturaSaltoCm,
        BigDecimal indicadorRendimientoW) {
	
}
