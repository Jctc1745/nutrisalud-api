package com.nutrisalud.api.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.ComparacionItem;
import com.nutrisalud.api.dto.ComparacionResponse;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.exception.ReglaNegocioException;

@Service
public class ComparacionService {

    private final UltimasEvaluaciones ultimas;

    public ComparacionService(UltimasEvaluaciones ultimas) {
        this.ultimas = ultimas;
    }

    @Transactional(readOnly = true)
    public ComparacionResponse comparar(String empresa, TipoEvaluacion tipo, boolean ascendente) {
        if (empresa == null || empresa.isBlank()) {
            throw new ReglaNegocioException("La empresa es obligatoria");
        }
        if (tipo == null) {
            throw new ReglaNegocioException("El tipo de evaluacion es obligatorio");
        }

        String emp = empresa.trim();
        List<ComparacionItem> items = tipo == TipoEvaluacion.IMC ? porImc(emp) : porSalto(emp);

        Comparator<ComparacionItem> porValor = Comparator.comparing(ComparacionItem::valor);
        items.sort(ascendente ? porValor : porValor.reversed());

        return new ComparacionResponse(emp, tipo, items.size(), items);
    }

    private List<ComparacionItem> porImc(String empresa) {
        return ultimas.imc(empresa, null, null).values().stream()
                .map(e -> {
                    Trabajador t = e.getTrabajador();
                    ClasificacionImc c = e.getClasificacion();
                    return new ComparacionItem(t.getNombres() + " " + t.getApellidos(), t.getDni(),
                            e.getFechaEvaluacion(), e.getImc(), c.getEtiqueta(), esRiesgo(c));
                })
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<ComparacionItem> porSalto(String empresa) {
        return ultimas.salto(empresa, null, null).values().stream()
                .map(e -> {
                    Trabajador t = e.getTrabajador();
                    return new ComparacionItem(t.getNombres() + " " + t.getApellidos(), t.getDni(),
                            e.getFechaEvaluacion(), e.getAlturaSaltoCm(),
                            e.getIndicadorRendimiento() + " W", false);
                })
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // Riesgo: bajo peso u obesidad de cualquier grado
    private boolean esRiesgo(ClasificacionImc c) {
        return c == ClasificacionImc.BAJO_PESO
                || c == ClasificacionImc.OBESIDAD_I
                || c == ClasificacionImc.OBESIDAD_II
                || c == ClasificacionImc.OBESIDAD_III;
    }
}