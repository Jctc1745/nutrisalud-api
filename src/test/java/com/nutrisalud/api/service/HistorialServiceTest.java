package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.nutrisalud.api.dto.HistorialItemResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;

@ExtendWith(MockitoExtension.class)
class HistorialServiceTest {

    @Mock
    private EvaluacionImcRepository imcRepository;

    @Mock
    private EvaluacionSaltoRepository saltoRepository;

    @InjectMocks
    private HistorialService service;

    private Trabajador trabajador() {
        Trabajador t = new Trabajador();
        t.setId(1L);
        t.setNombres("Juan");
        t.setApellidos("Perez");
        t.setDni("12345678");
        t.setEmpresa("Minera Andes SAC");
        return t;
    }

    private EvaluacionImc imc(LocalDateTime fecha) {
        EvaluacionImc e = new EvaluacionImc();
        e.setId(1L);
        e.setTrabajador(trabajador());
        e.setImc(new BigDecimal("22.86"));
        e.setClasificacion(ClasificacionImc.NORMAL);
        e.setFechaEvaluacion(fecha);
        return e;
    }

    private EvaluacionSalto salto(LocalDateTime fecha) {
        EvaluacionSalto e = new EvaluacionSalto();
        e.setId(2L);
        e.setTrabajador(trabajador());
        e.setAlturaSaltoCm(new BigDecimal("40.0"));
        e.setIndicadorRendimiento(new BigDecimal("3544.00"));
        e.setFechaEvaluacion(fecha);
        return e;
    }

    @Test
    void combinaImcYSaltoOrdenadosPorFechaDescendente() {
        when(imcRepository.buscar(eq(""), any(), any()))
                .thenReturn(List.of(imc(LocalDateTime.of(2026, 11, 1, 9, 0))));
        when(saltoRepository.buscar(eq(""), any(), any()))
                .thenReturn(List.of(salto(LocalDateTime.of(2026, 11, 5, 9, 0))));

        List<HistorialItemResponse> r = service.consultar(null, null, null, null);

        assertEquals(2, r.size());
        assertEquals(TipoEvaluacion.SALTO, r.get(0).tipo());
        assertEquals(TipoEvaluacion.IMC, r.get(1).tipo());
    }

    @Test
    void filtroPorTipoImcNoConsultaSalto() {
        when(imcRepository.buscar(eq("12345678"), any(), any()))
                .thenReturn(List.of(imc(LocalDateTime.of(2026, 11, 1, 9, 0))));

        List<HistorialItemResponse> r =
                service.consultar("12345678", TipoEvaluacion.IMC, null, null);

        assertEquals(1, r.size());
        assertEquals("IMC 22.86 - Normal", r.get(0).resumen());
        verifyNoInteractions(saltoRepository);
    }

    @Test
    void rechazaRangoDeFechasInvalido() {
        assertThrows(ReglaNegocioException.class, () -> service.consultar(
                null, null, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1)));
    }
}