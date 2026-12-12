package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nutrisalud.api.dto.ComparacionResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.exception.ReglaNegocioException;

@ExtendWith(MockitoExtension.class)
class ComparacionServiceTest {

    @Mock
    private UltimasEvaluaciones ultimas;

    @InjectMocks
    private ComparacionService service;

    private EvaluacionImc imc(
            Long id,
            String nombre,
            String dni,
            String valor,
            ClasificacionImc c) {

        Trabajador t = new Trabajador();

        t.setId(id);
        t.setNombres(nombre);
        t.setApellidos("Prueba");
        t.setDni(dni);

        EvaluacionImc e = new EvaluacionImc();

        e.setTrabajador(t);
        e.setImc(new BigDecimal(valor));
        e.setClasificacion(c);

        e.setFechaEvaluacion(
                LocalDateTime.of(2026, 12, 5, 9, 0));

        return e;
    }

    @Test
    void ordenaDeMayorAMenorYMarcaLosCasosDeRiesgo() {

        // Arrange
        Map<Long, EvaluacionImc> mapa = new LinkedHashMap<>();

        mapa.put(1L, imc(
                1L,
                "Juan",
                "11111111",
                "22.86",
                ClasificacionImc.NORMAL));

        mapa.put(2L, imc(
                2L,
                "Ana",
                "22222222",
                "32.87",
                ClasificacionImc.OBESIDAD_I));

        when(ultimas.imc("Minera Andes SAC", null, null))
                .thenReturn(mapa);

        // Act
        ComparacionResponse r = service.comparar(
                "Minera Andes SAC",
                TipoEvaluacion.IMC,
                false);

        // Assert
        assertEquals(2, r.totalTrabajadores());
        assertEquals("22222222", r.items().get(0).dni());
        assertTrue(r.items().get(0).riesgo());
        assertFalse(r.items().get(1).riesgo());
    }

    @Test
    void exigeLaEmpresa() {

        assertThrows(
                ReglaNegocioException.class,
                () -> service.comparar(
                        "  ",
                        TipoEvaluacion.IMC,
                        false));
    }
}