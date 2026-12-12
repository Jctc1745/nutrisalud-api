package com.nutrisalud.api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;

@Component
public class UltimasEvaluaciones {

    private static final LocalDateTime INICIO = LocalDateTime.of(1900, 1, 1, 0, 0);
    private static final LocalDateTime FIN = LocalDateTime.of(3000, 1, 1, 0, 0);

    private final EvaluacionImcRepository imcRepository;
    private final EvaluacionSaltoRepository saltoRepository;

    public UltimasEvaluaciones(EvaluacionImcRepository imcRepository,
                               EvaluacionSaltoRepository saltoRepository) {
        this.imcRepository = imcRepository;
        this.saltoRepository = saltoRepository;
    }

    /** Evaluacion de IMC mas reciente de cada trabajador (clave = id del trabajador). */
    public Map<Long, EvaluacionImc> imc(String empresa, LocalDate desde, LocalDate hasta) {
        Map<Long, EvaluacionImc> ultimas = new LinkedHashMap<>();
        // el repositorio devuelve de la mas reciente a la mas antigua
        for (EvaluacionImc e : imcRepository.buscar("", inicio(desde), fin(hasta))) {
            Trabajador t = e.getTrabajador();
            if (coincide(t, empresa)) {
                ultimas.putIfAbsent(t.getId(), e);
            }
        }
        return ultimas;
    }

    /** Evaluacion de salto mas reciente de cada trabajador (clave = id del trabajador). */
    public Map<Long, EvaluacionSalto> salto(String empresa, LocalDate desde, LocalDate hasta) {
        Map<Long, EvaluacionSalto> ultimas = new LinkedHashMap<>();
        for (EvaluacionSalto e : saltoRepository.buscar("", inicio(desde), fin(hasta))) {
            Trabajador t = e.getTrabajador();
            if (coincide(t, empresa)) {
                ultimas.putIfAbsent(t.getId(), e);
            }
        }
        return ultimas;
    }

    private boolean coincide(Trabajador t, String empresa) {
        return empresa == null || empresa.isBlank() || t.getEmpresa().equalsIgnoreCase(empresa.trim());
    }

    private LocalDateTime inicio(LocalDate desde) {
        return desde == null ? INICIO : desde.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate hasta) {
        return hasta == null ? FIN : hasta.plusDays(1).atStartOfDay();
    }
}