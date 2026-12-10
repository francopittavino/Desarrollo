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

/** CU020 Gestionar preguntas, CU021 Dar de alta, CU022 Modificar y CU023 Dar de baja pregunta. */
@Tag(name = "CU020 a CU023 - Preguntas")
@RestController
@RequestMapping("/api/preguntas")
@RequiredArgsConstructor
public class PreguntaController {

    private final PreguntaService preguntaService;

    /**
     * CU020.
     *
     * @param idCompetencia competencia
     * @param idFactor      factor
     * @param nombre        nombre de la pregunta (contiene)
     * @return 200 con las preguntas; 400 si no se ingresó ningún criterio
     */
    @Operation(summary = "CU020: busca preguntas por competencia, factor y nombre (al menos un criterio)")
    @GetMapping
    public ResponseEntity<List<PreguntaResumenResponse>> buscar(@RequestParam(required = false) Integer idCompetencia,
                                                                @RequestParam(required = false) Integer idFactor,
                                                                @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(preguntaService.buscar(idCompetencia, idFactor, nombre));
    }

    /**
     * @param id id de la pregunta
     * @return 200 con la pregunta y su grilla de ponderaciones; 404 si no existe
     */
    @Operation(summary = "Obtiene una pregunta con la grilla de ponderaciones")
    @GetMapping("/{id}")
    public ResponseEntity<PreguntaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(preguntaService.obtener(id));
    }

    /**
     * CU021.
     *
     * @param request datos de la pregunta y ponderaciones (deben sumar 10)
     * @return 201 con la pregunta creada; 400 si los datos no son válidos; 409 si está repetida
     */
    @Operation(summary = "CU021: da de alta una pregunta (las ponderaciones deben sumar 10)")
    @PostMapping
    public ResponseEntity<PreguntaResponse> crear(@Valid @RequestBody PreguntaRequest request) {
        PreguntaResponse creada = preguntaService.crear(request);
        return ResponseEntity.created(URI.create("/api/preguntas/" + creada.getId())).body(creada);
    }

    /**
     * CU022.
     *
     * @param id      id de la pregunta
     * @param request nuevos datos (competencia y factor no se modifican)
     * @return 200 con la pregunta modificada; 400, 404 o 409 según el error
     */
    @Operation(summary = "CU022: modifica una pregunta (competencia y factor son de solo lectura)")
    @PutMapping("/{id}")
    public ResponseEntity<PreguntaResponse> modificar(@PathVariable Integer id, @Valid @RequestBody PreguntaRequest request) {
        return ResponseEntity.ok(preguntaService.modificar(id, request));
    }

    /**
     * CU023: baja lógica; los observadores registran la auditoría.
     *
     * @param id     id de la pregunta
     * @param sesion sesión del consultor que la da de baja
     * @return 204 sin contenido; 404 si no existe
     */
    @Operation(summary = "CU023: da de baja lógicamente una pregunta y registra la auditoría")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer id,
                                          @Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        preguntaService.darDeBaja(id, sesion.getUsuario());
        return ResponseEntity.noContent().build();
    }
}
