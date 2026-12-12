package com.nutrisalud.api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.ArchivoReporte;
import com.nutrisalud.api.dto.DatosReporte;
import com.nutrisalud.api.dto.FilaReporte;
import com.nutrisalud.api.dto.IndicadoresResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.exception.ReglaNegocioException;

@Service
public class ReporteService {

    private final UltimasEvaluaciones ultimas;
    private final IndicadoresService indicadoresService;
    private final ReportePdfGenerator pdf;
    private final ReporteExcelGenerator excel;

    public ReporteService(UltimasEvaluaciones ultimas, IndicadoresService indicadoresService,
                          ReportePdfGenerator pdf, ReporteExcelGenerator excel) {
        this.ultimas = ultimas;
        this.indicadoresService = indicadoresService;
        this.pdf = pdf;
        this.excel = excel;
    }

    @Transactional(readOnly = true)
    public ArchivoReporte generar(String empresa, LocalDate desde, LocalDate hasta, String formato) {
        String fmt = formato == null ? "" : formato.trim().toLowerCase();
        if (!fmt.equals("pdf") && !fmt.equals("excel")) {
            throw new ReglaNegocioException("El formato debe ser pdf o excel");
        }

        DatosReporte datos = armar(empresa, desde, hasta);
        String base = "reporte-estadistico-" + slug(empresa) + "-"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

        if (fmt.equals("pdf")) {
            return new ArchivoReporte(base + ".pdf", "application/pdf", pdf.generar(datos));
        }
        return new ArchivoReporte(base + ".xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excel.generar(datos));
    }

    DatosReporte armar(String empresa, LocalDate desde, LocalDate hasta) {
        IndicadoresResponse indicadores = indicadoresService.consultar(empresa, desde, hasta);

        Map<Long, EvaluacionImc> imc = ultimas.imc(empresa, desde, hasta);
        Map<Long, EvaluacionSalto> salto = ultimas.salto(empresa, desde, hasta);
        Set<Long> ids = new LinkedHashSet<>(imc.keySet());
        ids.addAll(salto.keySet());

        List<FilaReporte> filas = ids.stream()
                .map(id -> {
                    EvaluacionImc i = imc.get(id);
                    EvaluacionSalto s = salto.get(id);
                    Trabajador t = i != null ? i.getTrabajador() : s.getTrabajador();
                    return new FilaReporte(t.getDni(), t.getApellidos() + ", " + t.getNombres(),
                            t.getEmpresa(),
                            i == null ? null : i.getImc(),
                            i == null ? null : i.getClasificacion().getEtiqueta(),
                            s == null ? null : s.getAlturaSaltoCm(),
                            s == null ? null : s.getIndicadorRendimiento());
                })
                .sorted(Comparator.comparing(FilaReporte::trabajador))
                .toList();

        return new DatosReporte(empresa, desde, hasta, LocalDateTime.now(), indicadores, filas);
    }

    private String slug(String empresa) {
        if (empresa == null || empresa.isBlank()) return "todas";
        String s = empresa.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-");
        return s.replaceAll("^-|-$", "");
    }
}