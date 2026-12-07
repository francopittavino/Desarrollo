package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.competencia.CompetenciaRequest;
import com.deso.capitalhumano.dto.competencia.CompetenciaResponse;
import com.deso.capitalhumano.dto.competencia.FactorResponse;
import com.deso.capitalhumano.service.CompetenciaService;
import com.deso.capitalhumano.service.FactorService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "CU012 / CU013 - Competencias")
@RestController
@RequestMapping("/api/competencias")
@RequiredArgsConstructor
public class CompetenciaController {

    private final CompetenciaService competenciaService;
    private final FactorService factorService;

    @Operation(summary = "CU012: busca competencias por nombre (contiene; vacío devuelve todas)")
    @GetMapping
    public ResponseEntity<List<CompetenciaResponse>> buscar(@RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(competenciaService.buscar(nombre));
    }

    @Operation(summary = "CU013: da de alta una competencia")
    @PostMapping
    public ResponseEntity<CompetenciaResponse> crear(@Valid @RequestBody CompetenciaRequest request) {
        CompetenciaResponse creada = competenciaService.crear(request);
        return ResponseEntity.created(URI.create("/api/competencias/" + creada.getId())).body(creada);
    }

    @Operation(summary = "Factores activos de la competencia, ordenados por número de orden")
    @GetMapping("/{id}/factores")
    public ResponseEntity<List<FactorResponse>> factores(@PathVariable Integer id) {
        return ResponseEntity.ok(factorService.listarPorCompetencia(id));
    }
}
