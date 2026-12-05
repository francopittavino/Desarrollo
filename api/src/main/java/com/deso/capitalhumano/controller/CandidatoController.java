package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.candidato.CandidatoResponse;
import com.deso.capitalhumano.dto.candidato.ResultadoImportacionResponse;
import com.deso.capitalhumano.exception.ValidacionException;
import com.deso.capitalhumano.service.CandidatoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Tag(name = "CU006 - Importar candidatos / búsqueda de candidatos")
@RestController
@RequestMapping("/api/candidatos")
@RequiredArgsConstructor
public class CandidatoController {

    private final CandidatoService candidatoService;

    @Operation(summary = "Busca candidatos por apellido, nombre y número de candidato (contiene)")
    @GetMapping
    public ResponseEntity<List<CandidatoResponse>> buscar(@RequestParam(required = false) String apellido,
                                                          @RequestParam(required = false) String nombre,
                                                          @RequestParam(required = false) String nroCandidato) {
        return ResponseEntity.ok(candidatoService.buscar(apellido, nombre, nroCandidato));
    }

    @Operation(summary = "CU006: importa los candidatos de un archivo CSV separado por punto y coma")
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResultadoImportacionResponse> importar(@RequestParam("archivo") MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new ValidacionException("Debe seleccionar un archivo CSV");
        }
        if (archivo.getOriginalFilename() == null || !archivo.getOriginalFilename().toLowerCase().endsWith(".csv")) {
            throw new ValidacionException("El archivo debe tener extensión .csv");
        }
        try (InputStream contenido = archivo.getInputStream()) {
            return ResponseEntity.ok(candidatoService.importar(contenido));
        } catch (IOException e) {
            throw new ValidacionException("No se pudo leer el archivo");
        }
    }
}
