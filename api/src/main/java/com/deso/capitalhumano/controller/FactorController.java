package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.competencia.FactorRequest;
import com.deso.capitalhumano.dto.competencia.FactorResponse;
import com.deso.capitalhumano.service.FactorService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/** CU016 Buscar factores y CU017 Dar de alta factor. */
@Tag(name = "CU016 / CU017 - Factores")
@RestController
@RequestMapping("/api/factores")
@RequiredArgsConstructor
public class FactorController {

    private final FactorService factorService;

    /**
     * @param competencia nombre de la competencia (contiene)
     * @param nombre      nombre del factor (contiene)
     * @return 200 con los factores encontrados
     */
    @Operation(summary = "CU016: busca factores por nombre de competencia y de factor (contiene)")
    @GetMapping
    public ResponseEntity<List<FactorResponse>> buscar(@RequestParam(required = false) String competencia,
                                                       @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(factorService.buscar(competencia, nombre));
    }

    /**
     * CU017: da de alta un factor en una competencia.
     *
     * @param request código, nombre, descripción, competencia y número de orden
     * @return 201 con el factor creado; 400 si faltan datos; 409 si el código, el nombre o el orden ya existen
     */
    @Operation(summary = "CU017: da de alta un factor en una competencia")
    @PostMapping
    public ResponseEntity<FactorResponse> crear(@Valid @RequestBody FactorRequest request) {
        FactorResponse creado = factorService.crear(request);
        return ResponseEntity.created(URI.create("/api/factores/" + creado.getId())).body(creado);
    }
}
