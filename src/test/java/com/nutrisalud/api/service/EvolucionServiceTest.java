package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.nutrisalud.api.dto.EvolucionResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@ExtendWith(MockitoExtension.class)
class EvolucionServiceTest {

    @Mock
    private TrabajadorRepository trabajadorRepository;

    @Mock
    private EvaluacionImcRepository imcRepository;

    @Mock
    private EvaluacionSaltoRepository saltoRepository;

    @InjectMocks
    private EvolucionService service;

    private EvaluacionImc imc(String valor, LocalDateTime fecha) {
        EvaluacionImc e = new EvaluacionImc();
        e.setImc(new BigDecimal(valor));
        e.setClasificacion(ClasificacionImc.NORMAL);
        e.setFechaEvaluacion(fecha);
        return e;
    }

    @Test
    void devuelveLosPuntosOrdenadosPorFechaAscendente() {
        // Arrange
        Trabajador t = new Trabajador();
        t.setNombres("Juan");
        t.setApellidos("Perez");
        t.setDni("12345678");
        t.setEmpresa("Minera Andes SAC");
        when(trabajadorRepository.findByDni("12345678")).thenReturn(Optional.of(t));
        when(imcRepository.buscar(eq("12345678"), any(), any())).thenReturn(List.of(
                imc("24.00", LocalDateTime.of(2026, 12, 5, 9, 0)),
                imc("22.00", LocalDateTime.of(2026, 11, 5, 9, 0))));
        when(saltoRepository.buscar(eq("12345678"), any(), any())).thenReturn(List.of());

        // Act
        EvolucionResponse r = service.consultar("12345678", null, null);

        // Assert
        assertEquals(2, r.imc().size());
        assertEquals(new BigDecimal("22.00"), r.imc().get(0).imc());
        assertTrue(r.salto().isEmpty());
    }

    @Test
    void lanzaErrorSiElTrabajadorNoExiste() {
        // Arrange
        when(trabajadorRepository.findByDni("00000000")).thenReturn(Optional.empty());

        // Act y Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.consultar("00000000", null, null));
    }
}