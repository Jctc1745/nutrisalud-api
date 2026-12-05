package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.nutrisalud.api.dto.ImcCorreccionRequest;
import com.nutrisalud.api.dto.ImcResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@ExtendWith(MockitoExtension.class)
class CorreccionEvaluacionTest {

    @Mock
    private TrabajadorRepository trabajadorRepository;

    @Mock
    private EvaluacionImcRepository imcRepository;

    @Mock
    private CorreoService correoService;

    @InjectMocks
    private ImcService service;

    private EvaluacionImc evaluacion(boolean anulada) {
        Trabajador t = new Trabajador();
        t.setId(1L);
        t.setNombres("Juan");
        t.setApellidos("Perez");
        t.setDni("12345678");

        EvaluacionImc e = new EvaluacionImc();
        e.setId(5L);
        e.setTrabajador(t);
        e.setPesoKg(new BigDecimal("70"));
        e.setTallaM(new BigDecimal("1.75"));
        e.setImc(new BigDecimal("22.86"));
        e.setClasificacion(ClasificacionImc.NORMAL);
        e.setAnulada(anulada);
        return e;
    }

    @Test
    void correccionRecalculaImcYClasificacion() {
        // Arrange
        when(imcRepository.findById(5L)).thenReturn(Optional.of(evaluacion(false)));
        when(imcRepository.save(any(EvaluacionImc.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ImcResponse r = service.corregir(5L,
                new ImcCorreccionRequest(new BigDecimal("95"), new BigDecimal("1.70")));

        // Assert
        assertEquals(new BigDecimal("32.87"), r.imc());
        assertEquals("Obesidad grado I", r.clasificacion());
    }

    @Test
    void anulaEvaluacionActiva() {
        // Arrange
        EvaluacionImc e = evaluacion(false);
        when(imcRepository.findById(5L)).thenReturn(Optional.of(e));

        // Act
        service.anular(5L);

        // Assert
        assertTrue(e.isAnulada());
        assertNotNull(e.getFechaModificacion());
    }

    @Test
    void noPermiteCorregirUnaEvaluacionAnulada() {
        // Arrange
        when(imcRepository.findById(5L)).thenReturn(Optional.of(evaluacion(true)));

        // Act y Assert
        assertThrows(ReglaNegocioException.class, () -> service.corregir(5L,
                new ImcCorreccionRequest(new BigDecimal("80"), new BigDecimal("1.70"))));
    }
}