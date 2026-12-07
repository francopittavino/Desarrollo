package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.config.SesionInterceptor;
import com.deso.capitalhumano.dto.ArchivoGenerado;
import com.deso.capitalhumano.dto.evaluacion.*;
import com.deso.capitalhumano.service.EvaluacionService;
import com.deso.capitalhumano.service.autenticacion.Sesion;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "CU025 - Evaluar a candidatos")
@RestController
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    @Operation(summary = "Pasos 4-6: verifica que los candidatos seleccionados no tengan cuestionarios activos o en proceso")
    @PostMapping("/verificar-candidatos")
    public ResponseEntity<Void> verificarCandidatos(@RequestBody IdsCandidatosRequest request) {
        evaluacionService.verificarCandidatos(request.getIdsCandidatos());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Pasos 8-9: competencias del puesto con su ponderación y las que no pueden evaluarse")
    @GetMapping("/puestos/{idPuesto}/competencias")
    public ResponseEntity<CompetenciasPuestoResponse> competenciasPuesto(@PathVariable Integer idPuesto) {
        return ResponseEntity.ok(evaluacionService.obtenerCompetenciasPuesto(idPuesto));
    }

    @Operation(summary = "Paso 11: genera las claves de ingreso de los candidatos a evaluar")
    @PostMapping("/claves")
    public ResponseEntity<List<CandidatoClaveResponse>> generarClaves(@RequestBody IdsCandidatosRequest request) {
        return ResponseEntity.ok(evaluacionService.generarClaves(request.getIdsCandidatos()));
    }

    @Operation(summary = "Pasos 12-13: guarda la evaluación y crea los cuestionarios en estado Activo")
    @PostMapping
    public ResponseEntity<EvaluacionResponse> crear(@Valid @RequestBody CrearEvaluacionRequest request,
                                                    @Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        EvaluacionResponse creada = evaluacionService.crearEvaluacion(request, sesion.getIdConsultor());
        return ResponseEntity.created(URI.create("/api/evaluaciones/" + creada.getId())).body(creada);
    }

    @Operation(summary = "Pasos 14-17: descarga el Excel con los candidatos y sus claves")
    @GetMapping("/{id}/claves.xls")
    public ResponseEntity<byte[]> exportarClaves(@PathVariable Integer id) {
        ArchivoGenerado archivo = evaluacionService.exportarClaves(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(archivo.getNombre(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(archivo.getContenido());
    }
}
