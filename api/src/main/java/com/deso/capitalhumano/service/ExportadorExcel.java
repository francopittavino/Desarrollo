package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dto.evaluacion.CandidatoClaveResponse;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/** CU025 pasos 15-17: genera el archivo Excel (.xls) con los candidatos y sus claves. */
@Component
public class ExportadorExcel {

    private static final List<String> COLUMNAS = List.of("Apellido", "Nombre", "Tipo documento", "Nro documento", "Clave de ingreso");

    public byte[] exportarClaves(String titulo, List<CandidatoClaveResponse> candidatos) {
        try (Workbook libro = new HSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Candidatos");
            Font negrita = libro.createFont();
            negrita.setBold(true);
            CellStyle estiloEncabezado = libro.createCellStyle();
            estiloEncabezado.setFont(negrita);

            Cell celdaTitulo = hoja.createRow(0).createCell(0);
            celdaTitulo.setCellValue(titulo);
            celdaTitulo.setCellStyle(estiloEncabezado);

            Row encabezado = hoja.createRow(2);
            for (int i = 0; i < COLUMNAS.size(); i++) {
                Cell celda = encabezado.createCell(i);
                celda.setCellValue(COLUMNAS.get(i));
                celda.setCellStyle(estiloEncabezado);
            }
            int nroFila = 3;
            for (CandidatoClaveResponse c : candidatos) {
                Row fila = hoja.createRow(nroFila++);
                fila.createCell(0).setCellValue(c.getApellido());
                fila.createCell(1).setCellValue(c.getNombre());
                fila.createCell(2).setCellValue(c.getTipoDoc());
                fila.createCell(3).setCellValue(c.getNroDoc());
                fila.createCell(4).setCellValue(c.getClave());
            }
            for (int i = 0; i < COLUMNAS.size(); i++) {
                hoja.autoSizeColumn(i);
            }
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el archivo Excel", e);
        }
    }
}
