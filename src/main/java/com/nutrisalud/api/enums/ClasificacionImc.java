package com.nutrisalud.api.enums;

import java.math.BigDecimal;

public enum ClasificacionImc {
    BAJO_PESO("Bajo peso"),
    NORMAL("Normal"),
    SOBREPESO("Sobrepeso"),
    OBESIDAD_I("Obesidad grado I"),
    OBESIDAD_II("Obesidad grado II"),
    OBESIDAD_III("Obesidad grado III");

    private final String etiqueta;

    ClasificacionImc(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }

    // Clasificación OMS
    public static ClasificacionImc desde(BigDecimal imc) {
        if (imc.compareTo(new BigDecimal("18.5")) < 0) return BAJO_PESO;
        if (imc.compareTo(new BigDecimal("25")) < 0)   return NORMAL;
        if (imc.compareTo(new BigDecimal("30")) < 0)   return SOBREPESO;
        if (imc.compareTo(new BigDecimal("35")) < 0)   return OBESIDAD_I;
        if (imc.compareTo(new BigDecimal("40")) < 0)   return OBESIDAD_II;
        return OBESIDAD_III;
    }
}