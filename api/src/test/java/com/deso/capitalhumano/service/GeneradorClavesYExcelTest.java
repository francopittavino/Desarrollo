package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dto.evaluacion.CandidatoClaveResponse;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GeneradorClavesYExcelTest {

    @RepeatedTest(20)
    void laClaveTiene8CaracteresConLetrasYDigitos() {
        String clave = new GeneradorClaves().generar();

        assertThat(clave).hasSize(8).containsPattern("[A-Z]").containsPattern("[0-9]");
        assertThat(GeneradorClaves.esValida(clave)).isTrue();
    }

    @Test
    void formatoDeClave() {
        assertThat(GeneradorClaves.esValida("ABCDEFGH")).isFalse();
        assertThat(GeneradorClaves.esValida("12345678")).isFalse();
        assertThat(GeneradorClaves.esValida("ABC123")).isFalse();
        assertThat(GeneradorClaves.esValida(null)).isFalse();
    }

    @Test
    void elExcelTieneTituloEncabezadoYUnaFilaPorCandidato() throws IOException {
        CandidatoClaveResponse c = new CandidatoClaveResponse(1, "00123", "GARCIA", "LUIS", "DNI", "28345678", "ABCD2345");

        byte[] contenido = new ExportadorExcel().exportarClaves("TITULO", List.of(c));

        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(contenido))) {
            Sheet hoja = libro.getSheetAt(0);
            assertThat(hoja.getRow(0).getCell(0).getStringCellValue()).isEqualTo("TITULO");
            assertThat(hoja.getRow(2).getCell(4).getStringCellValue()).isEqualTo("Clave de ingreso");
            assertThat(hoja.getRow(3).getCell(0).getStringCellValue()).isEqualTo("GARCIA");
            assertThat(hoja.getRow(3).getCell(4).getStringCellValue()).isEqualTo("ABCD2345");
        }
    }
}
