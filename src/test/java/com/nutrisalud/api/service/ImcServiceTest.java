package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.nutrisalud.api.dto.ImcRequest;
import com.nutrisalud.api.dto.ImcResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@ExtendWith(MockitoExtension.class)
class ImcServiceTest {

    @Mock
    private TrabajadorRepository trabajadorRepository;

    @Mock
    private EvaluacionImcRepository imcRepository;
    
    @Mock
    private CorreoService correoService;

    @InjectMocks
    private ImcService service;

    @Test
    void calculaImcConDosDecimales() {
        BigDecimal imc = ImcService.calcularImc(new BigDecimal("70"), new BigDecimal("1.75"));
        assertEquals(new BigDecimal("22.86"), imc);
    }

    @ParameterizedTest
    @CsvSource({
            "17.00, BAJO_PESO",
            "18.50, NORMAL",
            "24.99, NORMAL",
            "25.00, SOBREPESO",
            "30.00, OBESIDAD_I",
            "35.00, OBESIDAD_II",
            "40.00, OBESIDAD_III"
    })
    void clasificaSegunOms(String valor, ClasificacionImc esperada) {
        assertEquals(esperada, ClasificacionImc.desde(new BigDecimal(valor)));
    }

    @Test
    void registraEvaluacionCorrectamente() {
        Trabajador t = new Trabajador();
        t.setId(1L);
        t.setNombres("Juan");
        t.setApellidos("Perez");
        t.setDni("12345678");

        when(trabajadorRepository.findById(1L)).thenReturn(Optional.of(t));
        when(imcRepository.save(any(EvaluacionImc.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ImcResponse r = service.registrar(
                new ImcRequest(1L, new BigDecimal("95"), new BigDecimal("1.70")));

        assertEquals(new BigDecimal("32.87"), r.imc());
        assertEquals("Obesidad grado I", r.clasificacion());
    }

    @Test
    void lanzaErrorSiTrabajadorNoExiste() {
        when(trabajadorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(
                new ImcRequest(99L, new BigDecimal("70"), new BigDecimal("1.75"))));
    }
}