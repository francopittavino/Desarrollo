package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.config.SesionInterceptor;
import com.deso.capitalhumano.dto.pregunta.PreguntaRequest;
import com.deso.capitalhumano.dto.pregunta.PreguntaResponse;
import com.deso.capitalhumano.dto.pregunta.PreguntaResumenResponse;
import com.deso.capitalhumano.service.PreguntaService;
import com.deso.capitalhumano.service.autenticacion.Sesion;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "CU020 a CU023 - Preguntas")
@RestController
@RequestMapping("/api/preguntas")
@RequiredArgsConstructor
public class PreguntaController {

    private final PreguntaService preguntaService;

    @Operation(summary = "CU020: busca preguntas por competencia, factor y nombre (al menos un criterio)")
    @GetMapping
    public ResponseEntity<List<PreguntaResumenResponse>> buscar(@RequestParam(required = false) Integer idCompetencia,
                                                                @RequestParam(required = false) Integer idFactor,
                                                                @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(preguntaService.buscar(idCompetencia, idFactor, nombre));
    }

    @Operation(summary = "Obtiene una pregunta con la grilla de ponderaciones")
    @GetMapping("/{id}")
    public ResponseEntity<PreguntaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(preguntaService.obtener(id));
    }

    @Operation(summary = "CU021: da de alta una pregunta (las ponderaciones deben sumar 10)")
    @PostMapping
    public ResponseEntity<PreguntaResponse> crear(@Valid @RequestBody PreguntaRequest request) {
        PreguntaResponse creada = preguntaService.crear(request);
        return ResponseEntity.created(URI.create("/api/preguntas/" + creada.getId())).body(creada);
    }

    @Operation(summary = "CU022: modifica una pregunta (competencia y factor son de solo lectura)")
    @PutMapping("/{id}")
    public ResponseEntity<PreguntaResponse> modificar(@PathVariable Integer id, @Valid @RequestBody PreguntaRequest request) {
        return ResponseEntity.ok(preguntaService.modificar(id, request));
    }

    @Operation(summary = "CU023: da de baja lógicamente una pregunta y registra la auditoría")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer id,
                                          @Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        preguntaService.darDeBaja(id, sesion.getUsuario());
        return ResponseEntity.noContent().build();
    }
}
