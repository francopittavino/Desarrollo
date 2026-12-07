package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.opcion.OpcionRespuestaRequest;
import com.deso.capitalhumano.dto.opcion.OpcionRespuestaResponse;
import com.deso.capitalhumano.service.OpcionRespuestaService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "CU024 / CU029 - Opciones de respuesta")
@RestController
@RequestMapping("/api/opciones-respuesta")
@RequiredArgsConstructor
public class OpcionRespuestaController {

    private final OpcionRespuestaService opcionRespuestaService;

    @Operation(summary = "CU024: busca opciones de respuesta por nombre (contiene; vacío devuelve todas)")
    @GetMapping
    public ResponseEntity<List<OpcionRespuestaResponse>> buscar(@RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(opcionRespuestaService.buscar(nombre));
    }

    @Operation(summary = "Obtiene una opción de respuesta con sus ítems ordenados")
    @GetMapping("/{id}")
    public ResponseEntity<OpcionRespuestaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(opcionRespuestaService.obtener(id));
    }

    @Operation(summary = "CU029: da de alta una opción de respuesta con su lista de opciones")
    @PostMapping
    public ResponseEntity<OpcionRespuestaResponse> crear(@Valid @RequestBody OpcionRespuestaRequest request) {
        OpcionRespuestaResponse creada = opcionRespuestaService.crear(request);
        return ResponseEntity.created(URI.create("/api/opciones-respuesta/" + creada.getId())).body(creada);
    }
}
