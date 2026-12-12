package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import com.nutrisalud.api.dto.ConteoClasificacion;
import com.nutrisalud.api.dto.DatosReporte;
import com.nutrisalud.api.dto.FilaReporte;
import com.nutrisalud.api.dto.IndicadoresResponse;

class ReporteGeneradoresTest {

    private DatosReporte datos() {
        IndicadoresResponse ind = new IndicadoresResponse("Minera Andes SAC", 1, 1, 1,
                new BigDecimal("22.86"), new BigDecimal("40.0"), new BigDecimal("3544.00"),
                List.of(new ConteoClasificacion("Normal", 1, new BigDecimal("100.0"))));
        FilaReporte fila = new FilaReporte("12345678", "Perez Soto, Juan", "Minera Andes SAC",
                new BigDecimal("22.86"), "Normal", new BigDecimal("40.0"), new BigDecimal("3544.00"));
        return new DatosReporte("Minera Andes SAC", null, null,
                LocalDateTime.of(2026, 12, 20, 10, 0), ind, List.of(fila));
    }

    @Test
    void generaUnPdfValido() {
        // Act
        byte[] pdf = new ReportePdfGenerator().generar(datos());

        // Assert
        assertTrue(pdf.length > 500);
        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));
    }

    @Test
    void generaUnExcelConLasHojasYLosDatosEsperados() throws Exception {
        // Act
        byte[] xlsx = new ReporteExcelGenerator().generar(datos());

        // Assert
        try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertNotNull(libro.getSheet("Indicadores"));
            Sheet listado = libro.getSheet("Listado");
            assertNotNull(listado);
            assertEquals("12345678", listado.getRow(1).getCell(0).getStringCellValue());
            assertEquals(22.86, listado.getRow(1).getCell(3).getNumericCellValue(), 0.001);
        }
    }
}