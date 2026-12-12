package com.nutrisalud.api.dto;

import java.math.BigDecimal;

public record FilaReporte(String dni, String trabajador, String empresa,
                          BigDecimal imc, String clasificacion,
                          BigDecimal alturaSaltoCm, BigDecimal potenciaW) {
}