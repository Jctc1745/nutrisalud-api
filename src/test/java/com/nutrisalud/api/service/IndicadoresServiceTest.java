package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nutrisalud.api.dto.ConteoClasificacion;
import com.nutrisalud.api.dto.IndicadoresResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.enums.ClasificacionImc;

@ExtendWith(MockitoExtension.class)
class IndicadoresServiceTest {

    @Mock
    private UltimasEvaluaciones ultimas;

    @InjectMocks
    private IndicadoresService service;

    private EvaluacionImc imc(
            String valor,
            ClasificacionImc c) {

        EvaluacionImc e = new EvaluacionImc();

        e.setImc(new BigDecimal(valor));
        e.setClasificacion(c);

        return e;
    }

    @Test
    void calculaPromediosYDistribucion() {

        // Arrange
        Map<Long, EvaluacionImc> imc = new LinkedHashMap<>();

        imc.put(1L, imc(
                "22.86",
                ClasificacionImc.NORMAL));

        imc.put(2L, imc(
                "32.87",
                ClasificacionImc.OBESIDAD_I));

        EvaluacionSalto s = new EvaluacionSalto();

        s.setAlturaSaltoCm(new BigDecimal("40.0"));
        s.setIndicadorRendimiento(new BigDecimal("3544.00"));

        Map<Long, EvaluacionSalto> salto = new LinkedHashMap<>();

        salto.put(1L, s);

        when(ultimas.imc(null, null, null))
                .thenReturn(imc);

        when(ultimas.salto(null, null, null))
                .thenReturn(salto);

        // Act
        IndicadoresResponse r =
                service.consultar(null, null, null);

        // Assert
        assertEquals("Todas", r.empresa());

        assertEquals(2, r.trabajadoresEvaluados());

        assertEquals(
                new BigDecimal("27.87"),
                r.promedioImc());

        assertEquals(
                new BigDecimal("40.0"),
                r.promedioAlturaSaltoCm());

        ConteoClasificacion normal =
                r.distribucionImc()
                    .stream()
                    .filter(c -> c.clasificacion().equals("Normal"))
                    .findFirst()
                    .orElseThrow();

        assertEquals(1, normal.cantidad());

        assertEquals(
                new BigDecimal("50.0"),
                normal.porcentaje());
    }

    @Test
    void sinEvaluacionesDevuelveCerosYPromediosNulos() {

        // Arrange
        when(ultimas.imc("Empresa X", null, null))
                .thenReturn(new LinkedHashMap<>());

        when(ultimas.salto("Empresa X", null, null))
                .thenReturn(new LinkedHashMap<>());

        // Act
        IndicadoresResponse r =
                service.consultar("Empresa X", null, null);

        // Assert
        assertEquals(0, r.trabajadoresEvaluados());
        assertNull(r.promedioImc());
        assertEquals(6, r.distribucionImc().size());
    }
}