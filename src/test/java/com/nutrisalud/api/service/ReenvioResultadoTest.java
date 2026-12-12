package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nutrisalud.api.dto.NotificacionResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.NotificacionCorreo;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.enums.EstadoEnvio;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@ExtendWith(MockitoExtension.class)
class ReenvioResultadoTest {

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
        t.setCorreo("juan@correo.com");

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
    void reenviaElResultadoYDevuelveElEstadoDelEnvio() {

        // Arrange
        EvaluacionImc e = evaluacion(false);

        NotificacionCorreo n = new NotificacionCorreo();

        n.setEstado(EstadoEnvio.ENVIADO);
        n.setDestinatario("juan@correo.com");

        when(imcRepository.findById(5L))
                .thenReturn(Optional.of(e));

        when(correoService.notificarImc(e))
                .thenReturn(n);

        // Act
        NotificacionResponse r = service.reenviar(5L);

        // Assert
        assertEquals("ENVIADO", r.estado());

        assertEquals(
                "juan@correo.com",
                r.destinatario());
    }

    @Test
    void noReenviaUnaEvaluacionAnulada() {

        // Arrange
        when(imcRepository.findById(5L))
                .thenReturn(Optional.of(evaluacion(true)));

        // Act y Assert
        assertThrows(
                ReglaNegocioException.class,
                () -> service.reenviar(5L));

        verifyNoInteractions(correoService);
    }
}