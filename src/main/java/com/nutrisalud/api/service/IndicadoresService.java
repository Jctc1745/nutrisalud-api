package com.nutrisalud.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.ConteoClasificacion;
import com.nutrisalud.api.dto.IndicadoresResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.exception.ReglaNegocioException;

@Service
public class IndicadoresService {

    private final UltimasEvaluaciones ultimas;

    public IndicadoresService(UltimasEvaluaciones ultimas) {
        this.ultimas = ultimas;
    }

    @Transactional(readOnly = true)
    public IndicadoresResponse consultar(String empresa, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException(
                    "La fecha desde no puede ser posterior a la fecha hasta");
        }

        Map<Long, EvaluacionImc> imc = ultimas.imc(empresa, desde, hasta);
        Map<Long, EvaluacionSalto> salto = ultimas.salto(empresa, desde, hasta);

        Set<Long> evaluados = new HashSet<>(imc.keySet());
        evaluados.addAll(salto.keySet());

        BigDecimal promedioImc = promedio(
                imc.values().stream().map(EvaluacionImc::getImc).toList(), 2);
        BigDecimal promedioAltura = promedio(
                salto.values().stream().map(EvaluacionSalto::getAlturaSaltoCm).toList(), 1);
        BigDecimal promedioPotencia = promedio(
                salto.values().stream().map(EvaluacionSalto::getIndicadorRendimiento).toList(), 2);

        Map<ClasificacionImc, Long> conteo = imc.values().stream()
                .collect(Collectors.groupingBy(EvaluacionImc::getClasificacion, Collectors.counting()));

        List<ConteoClasificacion> distribucion = Arrays.stream(ClasificacionImc.values())
                .map(c -> {
                    long n = conteo.getOrDefault(c, 0L);
                    return new ConteoClasificacion(c.getEtiqueta(), n, porcentaje(n, imc.size()));
                })
                .toList();

        String nombreEmpresa = (empresa == null || empresa.isBlank()) ? "Todas" : empresa.trim();
        return new IndicadoresResponse(nombreEmpresa, evaluados.size(), imc.size(), salto.size(),
                promedioImc, promedioAltura, promedioPotencia, distribucion);
    }

    private BigDecimal promedio(Collection<BigDecimal> valores, int escala) {
        if (valores.isEmpty()) {
            return null;
        }
        BigDecimal suma = valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return suma.divide(BigDecimal.valueOf(valores.size()), escala, RoundingMode.HALF_UP);
    }

    private BigDecimal porcentaje(long cantidad, int total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return BigDecimal.valueOf(cantidad * 100).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);
    }
}