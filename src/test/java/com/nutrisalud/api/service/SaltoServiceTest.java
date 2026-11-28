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
import com.nutrisalud.api.dto.SaltoRequest;
import com.nutrisalud.api.dto.SaltoResponse;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@ExtendWith(MockitoExtension.class)
class SaltoServiceTest {

    @Mock
    private TrabajadorRepository trabajadorRepository;

    @Mock
    private EvaluacionSaltoRepository saltoRepository;
    
    @Mock
    private CorreoService correoService;

    @InjectMocks
    private SaltoService service;

    @Test
    void calculaAlturaDelSalto() {
        BigDecimal altura = SaltoService.calcularAltura(
                new BigDecimal("220.0"), new BigDecimal("260.0"));
        assertEquals(new BigDecimal("40.0"), altura);
    }

    @Test
    void calculaIndicadorSayers() {
        BigDecimal indicador = SaltoService.calcularIndicador(
                new BigDecimal("40.0"), new BigDecimal("70"));
        assertEquals(new BigDecimal("3544.00"), indicador);
    }

    @Test
    void indicadorNuncaEsNegativo() {
        BigDecimal indicador = SaltoService.calcularIndicador(
                BigDecimal.ZERO, new BigDecimal("20"));
        assertEquals(new BigDecimal("0.00"), indicador);
    }

    @Test
    void registraEvaluacionCorrectamente() {
        Trabajador t = new Trabajador();
        t.setId(1L);
        t.setNombres("Juan");
        t.setApellidos("Perez");
        t.setDni("12345678");

        when(trabajadorRepository.findById(1L)).thenReturn(Optional.of(t));
        when(saltoRepository.save(any(EvaluacionSalto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SaltoResponse r = service.registrar(new SaltoRequest(1L,
                new BigDecimal("70"), new BigDecimal("220.0"), new BigDecimal("260.0")));

        assertEquals(new BigDecimal("40.0"), r.alturaSaltoCm());
        assertEquals(new BigDecimal("3544.00"), r.indicadorRendimientoW());
    }

    @Test
    void rechazaAlcanceSaltoMenorQueAlcancePie() {
        Trabajador t = new Trabajador();
        t.setId(1L);
        when(trabajadorRepository.findById(1L)).thenReturn(Optional.of(t));

        assertThrows(ReglaNegocioException.class, () -> service.registrar(
                new SaltoRequest(1L, new BigDecimal("70"),
                        new BigDecimal("230.0"), new BigDecimal("220.0"))));
    }

    @Test
    void lanzaErrorSiTrabajadorNoExiste() {
        when(trabajadorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(
                new SaltoRequest(99L, new BigDecimal("70"),
                        new BigDecimal("220.0"), new BigDecimal("260.0"))));
    }
}