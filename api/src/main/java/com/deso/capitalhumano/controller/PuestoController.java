package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.puesto.PuestoRequest;
import com.deso.capitalhumano.dto.puesto.PuestoResponse;
import com.deso.capitalhumano.dto.puesto.PuestoResumenResponse;
import com.deso.capitalhumano.service.PuestoService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "CU008 / CU009 - Puestos")
@RestController
@RequestMapping("/api/puestos")
@RequiredArgsConstructor
public class PuestoController {

    private final PuestoService puestoService;

    @Operation(summary = "CU008: busca puestos por código, nombre y empresa (contiene)")
    @GetMapping
    public ResponseEntity<List<PuestoResumenResponse>> buscar(@RequestParam(required = false) String codigo,
                                                              @RequestParam(required = false) String nombre,
                                                              @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(puestoService.buscar(codigo, nombre, empresa));
    }

    @Operation(summary = "Obtiene un puesto con sus características")
    @GetMapping("/{id}")
    public ResponseEntity<PuestoResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(puestoService.obtener(id));
    }

    @Operation(summary = "CU009: da de alta un puesto con sus competencias y ponderaciones")
    @PostMapping
    public ResponseEntity<PuestoResponse> crear(@Valid @RequestBody PuestoRequest request) {
        PuestoResponse creado = puestoService.crear(request);
        return ResponseEntity.created(URI.create("/api/puestos/" + creado.getId())).body(creado);
    }
}
