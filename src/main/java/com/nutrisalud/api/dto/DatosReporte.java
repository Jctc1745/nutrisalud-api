package com.nutrisalud.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record DatosReporte(String empresa, LocalDate desde, LocalDate hasta,
                           LocalDateTime generadoEn, IndicadoresResponse indicadores,
                           List<FilaReporte> filas) {

    public String nombreEmpresa() {
        return (empresa == null || empresa.isBlank()) ? "Todas" : empresa.trim();
    }

    public String periodo() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (desde == null && hasta == null) return "Todo el historial";
        if (desde != null && hasta != null) return desde.format(f) + " al " + hasta.format(f);
        return desde != null ? "Desde " + desde.format(f) : "Hasta " + hasta.format(f);
    }
}