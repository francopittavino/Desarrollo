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

/** CU024 Gestionar opciones de respuesta y CU029 Dar de alta opción de respuesta. */
@Tag(name = "CU024 / CU029 - Opciones de respuesta")
@RestController
@RequestMapping("/api/opciones-respuesta")
@RequiredArgsConstructor
public class OpcionRespuestaController {

    private final OpcionRespuestaService opcionRespuestaService;

    /**
     * CU024.
     *
     * @param nombre nombre (contiene); vacío devuelve todas
     * @return 200 con las opciones activas y sus ítems
     */
    @Operation(summary = "CU024: busca opciones de respuesta por nombre (contiene; vacío devuelve todas)")
    @GetMapping
    public ResponseEntity<List<OpcionRespuestaResponse>> buscar(@RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(opcionRespuestaService.buscar(nombre));
    }

    /**
     * @param id id de la opción de respuesta
     * @return 200 con la opción y sus ítems ordenados; 404 si no existe
     */
    @Operation(summary = "Obtiene una opción de respuesta con sus ítems ordenados")
    @GetMapping("/{id}")
    public ResponseEntity<OpcionRespuestaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(opcionRespuestaService.obtener(id));
    }

    /**
     * CU029.
     *
     * @param request nombre, descripción y lista de opciones (al menos 2, orden consecutivo)
     * @return 201 con la opción creada; 400 si los datos no son válidos; 409 si el nombre ya existe
     */
    @Operation(summary = "CU029: da de alta una opción de respuesta con su lista de opciones")
    @PostMapping
    public ResponseEntity<OpcionRespuestaResponse> crear(@Valid @RequestBody OpcionRespuestaRequest request) {
        OpcionRespuestaResponse creada = opcionRespuestaService.crear(request);
        return ResponseEntity.created(URI.create("/api/opciones-respuesta/" + creada.getId())).body(creada);
    }
}
