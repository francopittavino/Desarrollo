package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.config.SesionInterceptor;
import com.deso.capitalhumano.dto.cuestionario.BloqueResponse;
import com.deso.capitalhumano.dto.cuestionario.EstadoCuestionarioResponse;
import com.deso.capitalhumano.dto.cuestionario.ResponderBloqueRequest;
import com.deso.capitalhumano.service.CuestionarioService;
import com.deso.capitalhumano.service.autenticacion.Sesion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Endpoints del candidato: el cuestionario se toma de la sesión iniciada con documento y clave. */
@Tag(name = "CU026 - Completar cuestionario")
@RestController
@RequestMapping("/api/cuestionario")
@RequiredArgsConstructor
public class CuestionarioController {

    private final CuestionarioService cuestionarioService;

    @Operation(summary = "Paso 1: registra el ingreso, verifica plazos y devuelve instrucciones y estado")
    @PostMapping("/ingreso")
    public ResponseEntity<EstadoCuestionarioResponse> ingresar(@Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        return ResponseEntity.ok(cuestionarioService.ingresar(sesion.getIdCuestionario()));
    }

    @Operation(summary = "Paso 3: acepta las instrucciones, arma el cuestionario y pasa a En Proceso")
    @PostMapping("/iniciar")
    public ResponseEntity<EstadoCuestionarioResponse> iniciar(@Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        return ResponseEntity.ok(cuestionarioService.iniciar(sesion.getIdCuestionario()));
    }

    @Operation(summary = "Paso 4: preguntas del bloque actual (primer bloque sin responder)")
    @GetMapping("/bloque")
    public ResponseEntity<BloqueResponse> bloqueActual(@Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        return ResponseEntity.ok(cuestionarioService.obtenerBloqueActual(sesion.getIdCuestionario()));
    }

    @Operation(summary = "Pasos 5-8: guarda las respuestas del bloque; en el último calcula los resultados")
    @PostMapping("/bloque")
    public ResponseEntity<EstadoCuestionarioResponse> responderBloque(@RequestBody ResponderBloqueRequest request,
                                                                      @Parameter(hidden = true) @RequestAttribute(SesionInterceptor.ATRIBUTO_SESION) Sesion sesion) {
        return ResponseEntity.ok(cuestionarioService.responderBloque(sesion.getIdCuestionario(), request));
    }
}
