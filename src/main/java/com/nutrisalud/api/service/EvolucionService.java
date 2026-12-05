package com.nutrisalud.api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.EvolucionResponse;
import com.nutrisalud.api.dto.PuntoImc;
import com.nutrisalud.api.dto.PuntoSalto;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@Service
public class EvolucionService {

    private static final LocalDateTime INICIO = LocalDateTime.of(1900, 1, 1, 0, 0);
    private static final LocalDateTime FIN = LocalDateTime.of(3000, 1, 1, 0, 0);

    private final TrabajadorRepository trabajadorRepository;
    private final EvaluacionImcRepository imcRepository;
    private final EvaluacionSaltoRepository saltoRepository;

    public EvolucionService(TrabajadorRepository trabajadorRepository,
                            EvaluacionImcRepository imcRepository,
                            EvaluacionSaltoRepository saltoRepository) {
        this.trabajadorRepository = trabajadorRepository;
        this.imcRepository = imcRepository;
        this.saltoRepository = saltoRepository;
    }

    @Transactional(readOnly = true)
    public EvolucionResponse consultar(String dni, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException(
                    "La fecha desde no puede ser posterior a la fecha hasta");
        }

        String dniFiltro = dni == null ? "" : dni.trim();
        Trabajador t = trabajadorRepository.findByDni(dniFiltro)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un trabajador con el DNI " + dniFiltro));

        LocalDateTime inicio = desde == null ? INICIO : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? FIN : hasta.plusDays(1).atStartOfDay();

        List<PuntoImc> imc = imcRepository.buscar(dniFiltro, inicio, fin).stream()
                .sorted(Comparator.comparing(EvaluacionImc::getFechaEvaluacion))
                .map(e -> new PuntoImc(e.getFechaEvaluacion(), e.getImc(),
                        e.getClasificacion().getEtiqueta()))
                .toList();

        List<PuntoSalto> salto = saltoRepository.buscar(dniFiltro, inicio, fin).stream()
                .sorted(Comparator.comparing(EvaluacionSalto::getFechaEvaluacion))
                .map(e -> new PuntoSalto(e.getFechaEvaluacion(), e.getAlturaSaltoCm(),
                        e.getIndicadorRendimiento()))
                .toList();

        return new EvolucionResponse(t.getNombres() + " " + t.getApellidos(),
                t.getDni(), t.getEmpresa(), imc, salto);
    }
}