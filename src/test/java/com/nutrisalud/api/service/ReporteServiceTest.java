package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.nutrisalud.api.dto.ArchivoReporte;
import com.nutrisalud.api.dto.DatosReporte;
import com.nutrisalud.api.dto.IndicadoresResponse;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.exception.ReglaNegocioException;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private UltimasEvaluaciones ultimas;

    @Mock
    private IndicadoresService indicadoresService;

    @Mock
    private ReportePdfGenerator pdf;

    @Mock
    private ReporteExcelGenerator excel;

    @InjectMocks
    private ReporteService service;

    private IndicadoresResponse vacios() {
        return new IndicadoresResponse("Todas", 0, 0, 0, null, null, null, List.of());
    }

    private Trabajador trabajador(Long id, String apellidos, String nombres, String dni) {
        Trabajador t = new Trabajador();
        t.setId(id);
        t.setApellidos(apellidos);
        t.setNombres(nombres);
        t.setDni(dni);
        t.setEmpresa("Minera Andes SAC");
        return t;
    }

    @Test
    void rechazaUnFormatoNoSoportado() {
        assertThrows(ReglaNegocioException.class,
                () -> service.generar(null, null, null, "word"));
    }

    @Test
    void generaElPdfConNombreYTipoCorrectos() {
        // Arrange
        when(ultimas.imc(null, null, null)).thenReturn(new LinkedHashMap<>());
        when(ultimas.salto(null, null, null)).thenReturn(new LinkedHashMap<>());
        when(indicadoresService.consultar(null, null, null)).thenReturn(vacios());
        when(pdf.generar(any(DatosReporte.class))).thenReturn(new byte[] {1, 2, 3});

        // Act
        ArchivoReporte a = service.generar(null, null, null, "pdf");

        // Assert
        assertTrue(a.nombre().startsWith("reporte-estadistico-todas-"));
        assertTrue(a.nombre().endsWith(".pdf"));
        assertEquals("application/pdf", a.contentType());
    }

    @Test
    void armaElListadoOrdenadoEIncluyeTrabajadoresConUnSoloTipo() {
        // Arrange
        EvaluacionImc imc = new EvaluacionImc();
        imc.setTrabajador(trabajador(1L, "Zegarra", "Luis", "11111111"));
        imc.setImc(new BigDecimal("22.86"));
        imc.setClasificacion(ClasificacionImc.NORMAL);

        EvaluacionSalto salto = new EvaluacionSalto();
        salto.setTrabajador(trabajador(2L, "Alvarez", "Ana", "22222222"));
        salto.setAlturaSaltoCm(new BigDecimal("40.0"));
        salto.setIndicadorRendimiento(new BigDecimal("3544.00"));

        when(ultimas.imc(null, null, null)).thenReturn(Map.of(1L, imc));
        when(ultimas.salto(null, null, null)).thenReturn(Map.of(2L, salto));
        when(indicadoresService.consultar(null, null, null)).thenReturn(vacios());

        // Act
        DatosReporte d = service.armar(null, null, null);

        // Assert
        assertEquals(2, d.filas().size());
        assertEquals("22222222", d.filas().get(0).dni());
        assertNull(d.filas().get(0).imc());
        assertNull(d.filas().get(1).alturaSaltoCm());
    }
}