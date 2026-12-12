package com.nutrisalud.api.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.nutrisalud.api.dto.ConteoClasificacion;
import com.nutrisalud.api.dto.DatosReporte;
import com.nutrisalud.api.dto.FilaReporte;
import com.nutrisalud.api.dto.IndicadoresResponse;

@Component
public class ReportePdfGenerator {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final java.awt.Color NEGRO = new java.awt.Color(21, 21, 21);

    private final Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private final Font subtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private final Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private final Font cabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.WHITE);

    public byte[] generar(DatosReporte d) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        try {
            PdfWriter.getInstance(doc, salida);
            doc.open();

            doc.add(new Paragraph("NutriSalud - Reporte estadistico", titulo));
            doc.add(new Paragraph("Empresa: " + d.nombreEmpresa(), normal));
            doc.add(new Paragraph("Periodo: " + d.periodo(), normal));
            doc.add(new Paragraph("Fecha de generacion: " + d.generadoEn().format(FECHA_HORA), normal));
            doc.add(new Paragraph(" "));

            IndicadoresResponse ind = d.indicadores();
            doc.add(new Paragraph("Indicadores", subtitulo));
            PdfPTable tInd = new PdfPTable(new float[] {3f, 1.5f});
            tInd.setWidthPercentage(40);
            tInd.setHorizontalAlignment(Element.ALIGN_LEFT);
            tInd.setSpacingBefore(4);
            tInd.addCell(celdaCabecera("Indicador"));
            tInd.addCell(celdaCabecera("Valor"));
            fila(tInd, "Trabajadores evaluados", String.valueOf(ind.trabajadoresEvaluados()));
            fila(tInd, "Trabajadores con IMC", String.valueOf(ind.trabajadoresConImc()));
            fila(tInd, "Trabajadores con salto vertical", String.valueOf(ind.trabajadoresConSalto()));
            fila(tInd, "Promedio de IMC", texto(ind.promedioImc()));
            fila(tInd, "Promedio de altura de salto (cm)", texto(ind.promedioAlturaSaltoCm()));
            fila(tInd, "Promedio de potencia (W)", texto(ind.promedioPotenciaW()));
            doc.add(tInd);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Distribucion de clasificaciones del IMC", subtitulo));
            PdfPTable tDist = new PdfPTable(new float[] {3f, 1f, 1f});
            tDist.setWidthPercentage(40);
            tDist.setHorizontalAlignment(Element.ALIGN_LEFT);
            tDist.setSpacingBefore(4);
            tDist.addCell(celdaCabecera("Clasificacion"));
            tDist.addCell(celdaCabecera("Cantidad"));
            tDist.addCell(celdaCabecera("%"));
            for (ConteoClasificacion c : ind.distribucionImc()) {
                tDist.addCell(celda(c.clasificacion()));
                tDist.addCell(celda(String.valueOf(c.cantidad())));
                tDist.addCell(celda(texto(c.porcentaje())));
            }
            doc.add(tDist);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Listado (ultima evaluacion de cada trabajador)", subtitulo));
            PdfPTable tLista = new PdfPTable(new float[] {1.2f, 3f, 2.6f, 1f, 1.8f, 1.2f, 1.4f});
            tLista.setWidthPercentage(100);
            tLista.setSpacingBefore(4);
            tLista.setHeaderRows(1);
            for (String h : new String[] {"DNI", "Trabajador", "Empresa", "IMC", "Clasificacion", "Salto (cm)", "Potencia (W)"}) {
                tLista.addCell(celdaCabecera(h));
            }
            for (FilaReporte f : d.filas()) {
                tLista.addCell(celda(f.dni()));
                tLista.addCell(celda(f.trabajador()));
                tLista.addCell(celda(f.empresa()));
                tLista.addCell(celda(texto(f.imc())));
                tLista.addCell(celda(f.clasificacion() == null ? "-" : f.clasificacion()));
                tLista.addCell(celda(texto(f.alturaSaltoCm())));
                tLista.addCell(celda(texto(f.potenciaW())));
            }
            doc.add(tLista);
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        } finally {
            doc.close();
        }
        return salida.toByteArray();
    }

    private void fila(PdfPTable tabla, String etiqueta, String valor) {
        tabla.addCell(celda(etiqueta));
        tabla.addCell(celda(valor));
    }

    private PdfPCell celdaCabecera(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, cabecera));
        c.setBackgroundColor(NEGRO);
        c.setPadding(4);
        return c;
    }

    private PdfPCell celda(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, normal));
        c.setPadding(4);
        return c;
    }

    private String texto(BigDecimal v) {
        return v == null ? "-" : v.toPlainString();
    }
}