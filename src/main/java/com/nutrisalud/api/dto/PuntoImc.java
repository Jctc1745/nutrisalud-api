package com.nutrisalud.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PuntoImc(LocalDateTime fecha, BigDecimal imc, String clasificacion) {
	
}
