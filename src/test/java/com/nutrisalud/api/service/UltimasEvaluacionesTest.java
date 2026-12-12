package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;

@ExtendWith(MockitoExtension.class)
class UltimasEvaluacionesTest {

    @Mock
    private EvaluacionImcRepository imcRepository;

    @Mock
    private EvaluacionSaltoRepository saltoRepository;

    @InjectMocks
    private UltimasEvaluaciones ultimas;

    private Trabajador trabajador(Long id, String empresa) {
        Trabajador t = new Trabajador();
        t.setId(id);
        t.setEmpresa(empresa);
        return t;
    }

    private EvaluacionImc imc(
            Trabajador t,
            String valor,
            LocalDateTime fecha) {

        EvaluacionImc e = new EvaluacionImc();

        e.setTrabajador(t);
        e.setImc(new BigDecimal(valor));
        e.setFechaEvaluacion(fecha);

        return e;
    }

    @Test
    void conservaSoloLaEvaluacionMasRecienteDeCadaTrabajador() {

        // Arrange
        Trabajador a = trabajador(1L, "Minera Andes SAC");

        when(imcRepository.buscar(eq(""), any(), any()))
                .thenReturn(List.of(
                    imc(a, "26.78",
                        LocalDateTime.of(2026, 12, 5, 9, 0)),
                    imc(a, "22.86",
                        LocalDateTime.of(2026, 11, 5, 9, 0))
                ));

        // Act
        Map<Long, EvaluacionImc> r =
                ultimas.imc(null, null, null);

        // Assert
        assertEquals(1, r.size());

        assertEquals(
                new BigDecimal("26.78"),
                r.get(1L).getImc());
    }

    @Test
    void filtraPorEmpresaSinDistinguirMayusculas() {

        // Arrange
        Trabajador a = trabajador(1L, "Minera Andes SAC");
        Trabajador b = trabajador(2L, "Constructora Lima SAC");

        when(imcRepository.buscar(eq(""), any(), any()))
                .thenReturn(List.of(
                    imc(a, "22.86",
                        LocalDateTime.of(2026, 12, 5, 9, 0)),
                    imc(b, "30.10",
                        LocalDateTime.of(2026, 12, 4, 9, 0))
                ));

        // Act
        Map<Long, EvaluacionImc> r =
                ultimas.imc("minera andes sac", null, null);

        // Assert
        assertEquals(1, r.size());
        assertTrue(r.containsKey(1L));
    }
}