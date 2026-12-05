package com.nutrisalud.api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.HistorialItemResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;

@Service
public class HistorialService {

    private static final LocalDateTime INICIO = LocalDateTime.of(1900, 1, 1, 0, 0);
    private static final LocalDateTime FIN = LocalDateTime.of(3000, 1, 1, 0, 0);

    private final EvaluacionImcRepository imcRepository;
    private final EvaluacionSaltoRepository saltoRepository;

    public HistorialService(EvaluacionImcRepository imcRepository,
                            EvaluacionSaltoRepository saltoRepository) {
        this.imcRepository = imcRepository;
        this.saltoRepository = saltoRepository;
    }

    @Transactional(readOnly = true)
    public List<HistorialItemResponse> consultar(String dni, TipoEvaluacion tipo,
                                                 LocalDate desde, LocalDate hasta) {
        return consultar(dni, null, tipo, desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<HistorialItemResponse> consultar(String dni, String empresa, TipoEvaluacion tipo,
                                                 LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException(
                    "La fecha desde no puede ser posterior a la fecha hasta");
        }

        String dniFiltro = dni == null ? "" : dni.trim();
        String empresaFiltro = empresa == null ? "" : empresa.trim();
        LocalDateTime inicio = desde == null ? INICIO : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? FIN : hasta.plusDays(1).atStartOfDay();

        List<HistorialItemResponse> resultado = new ArrayList<>();

        if (tipo == null || tipo == TipoEvaluacion.IMC) {
            imcRepository.buscar(dniFiltro, inicio, fin)
                    .forEach(e -> resultado.add(deImc(e)));
        }
        if (tipo == null || tipo == TipoEvaluacion.SALTO) {
            saltoRepository.buscar(dniFiltro, inicio, fin)
                    .forEach(e -> resultado.add(deSalto(e)));
        }

        if (!empresaFiltro.isEmpty()) {
            resultado.removeIf(i -> !i.empresa().equalsIgnoreCase(empresaFiltro));
        }

        resultado.sort(Comparator.comparing(HistorialItemResponse::fecha).reversed());
        return resultado;
    }

    private HistorialItemResponse deImc(EvaluacionImc e) {
        Trabajador t = e.getTrabajador();
        String resumen = "IMC " + e.getImc() + " - " + e.getClasificacion().getEtiqueta();
        return new HistorialItemResponse(TipoEvaluacion.IMC, e.getId(), e.getFechaEvaluacion(),
                t.getId(), t.getNombres() + " " + t.getApellidos(), t.getDni(), t.getEmpresa(),
                e.getImc(), e.getClasificacion().getEtiqueta(), null, null, resumen);
    }

    private HistorialItemResponse deSalto(EvaluacionSalto e) {
        Trabajador t = e.getTrabajador();
        String resumen = "Salto " + e.getAlturaSaltoCm() + " cm - "
                + e.getIndicadorRendimiento() + " W";
        return new HistorialItemResponse(TipoEvaluacion.SALTO, e.getId(), e.getFechaEvaluacion(),
                t.getId(), t.getNombres() + " " + t.getApellidos(), t.getDni(), t.getEmpresa(),
                null, null, e.getAlturaSaltoCm(), e.getIndicadorRendimiento(), resumen);
    }
}