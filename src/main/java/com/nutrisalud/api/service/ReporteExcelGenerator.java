package com.nutrisalud.api.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import com.nutrisalud.api.dto.ConteoClasificacion;
import com.nutrisalud.api.dto.DatosReporte;
import com.nutrisalud.api.dto.FilaReporte;
import com.nutrisalud.api.dto.IndicadoresResponse;

@Component
public class ReporteExcelGenerator {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generar(DatosReporte d) {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            CellStyle cabecera = estiloCabecera(libro);
            hojaIndicadores(libro, d, cabecera);
            hojaListado(libro, d, cabecera);
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void hojaIndicadores(XSSFWorkbook libro, DatosReporte d, CellStyle cabecera) {
        Sheet hoja = libro.createSheet("Indicadores");
        hoja.setColumnWidth(0, 40 * 256);
        hoja.setColumnWidth(1, 25 * 256);
        hoja.setColumnWidth(2, 12 * 256);

        IndicadoresResponse ind = d.indicadores();
        int n = 0;
        n = fila(hoja, n, "Reporte estadistico NutriSalud", "");
        n = fila(hoja, n, "Empresa", d.nombreEmpresa());
        n = fila(hoja, n, "Periodo", d.periodo());
        n = fila(hoja, n, "Fecha de generacion", d.generadoEn().format(FECHA_HORA));
        n++;

        Row cab = hoja.createRow(n++);
        celda(cab, 0, "Indicador", cabecera);
        celda(cab, 1, "Valor", cabecera);
        n = fila(hoja, n, "Trabajadores evaluados", String.valueOf(ind.trabajadoresEvaluados()));
        n = fila(hoja, n, "Trabajadores con IMC", String.valueOf(ind.trabajadoresConImc()));
        n = fila(hoja, n, "Trabajadores con salto vertical", String.valueOf(ind.trabajadoresConSalto()));
        n = fila(hoja, n, "Promedio de IMC", texto(ind.promedioImc()));
        n = fila(hoja, n, "Promedio de altura de salto (cm)", texto(ind.promedioAlturaSaltoCm()));
        n = fila(hoja, n, "Promedio de potencia (W)", texto(ind.promedioPotenciaW()));
        n++;

        Row cab2 = hoja.createRow(n++);
        celda(cab2, 0, "Clasificacion del IMC", cabecera);
        celda(cab2, 1, "Cantidad", cabecera);
        celda(cab2, 2, "%", cabecera);
        for (ConteoClasificacion c : ind.distribucionImc()) {
            Row r = hoja.createRow(n++);
            r.createCell(0).setCellValue(c.clasificacion());
            r.createCell(1).setCellValue(c.cantidad());
            r.createCell(2).setCellValue(c.porcentaje().doubleValue());
        }
    }

    private void hojaListado(XSSFWorkbook libro, DatosReporte d, CellStyle cabecera) {
        Sheet hoja = libro.createSheet("Listado");
        int[] anchos = {14, 32, 28, 10, 20, 12, 14};
        for (int i = 0; i < anchos.length; i++) {
            hoja.setColumnWidth(i, anchos[i] * 256);
        }

        Row cab = hoja.createRow(0);
        String[] titulos = {"DNI", "Trabajador", "Empresa", "IMC", "Clasificacion", "Salto (cm)", "Potencia (W)"};
        for (int i = 0; i < titulos.length; i++) {
            celda(cab, i, titulos[i], cabecera);
        }

        int n = 1;
        for (FilaReporte f : d.filas()) {
            Row r = hoja.createRow(n++);
            r.createCell(0).setCellValue(f.dni());
            r.createCell(1).setCellValue(f.trabajador());
            r.createCell(2).setCellValue(f.empresa());
            numero(r, 3, f.imc());
            if (f.clasificacion() != null) {
                r.createCell(4).setCellValue(f.clasificacion());
            }
            numero(r, 5, f.alturaSaltoCm());
            numero(r, 6, f.potenciaW());
        }
    }

    private int fila(Sheet hoja, int n, String etiqueta, String valor) {
        Row r = hoja.createRow(n);
        r.createCell(0).setCellValue(etiqueta);
        r.createCell(1).setCellValue(valor);
        return n + 1;
    }

    private void celda(Row fila, int col, String valor, CellStyle estilo) {
        Cell c = fila.createCell(col);
        c.setCellValue(valor);
        c.setCellStyle(estilo);
    }

    private void numero(Row fila, int col, BigDecimal valor) {
        if (valor != null) {
            fila.createCell(col).setCellValue(valor.doubleValue());
        }
    }

    private String texto(BigDecimal v) {
        return v == null ? "-" : v.toPlainString();
    }

    private CellStyle estiloCabecera(XSSFWorkbook libro) {
        XSSFCellStyle estilo = libro.createCellStyle();
        estilo.setFillForegroundColor(new XSSFColor(new byte[] {21, 21, 21}, null));
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font fuente = libro.createFont();
        fuente.setBold(true);
        fuente.setColor(IndexedColors.WHITE.getIndex());
        estilo.setFont(fuente);
        return estilo;
    }
}