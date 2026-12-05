package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.evaluacion.EvaluacionResponse;
import com.deso.capitalhumano.dto.reporte.OrdenMeritoResponse;
import com.deso.capitalhumano.dto.reporte.PuestoEvaluadoResponse;
import com.deso.capitalhumano.service.OrdenMeritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "CU028 - Emitir orden de mérito")
@RestController
@RequestMapping("/api/orden-merito")
@RequiredArgsConstructor
public class OrdenMeritoController {

    private final OrdenMeritoService ordenMeritoService;

    @Operation(summary = "Pasos 3-4: puestos con cantidad de candidatos y evaluaciones completas (al menos un criterio)")
    @GetMapping("/puestos")
    public ResponseEntity<List<PuestoEvaluadoResponse>> buscarPuestos(@RequestParam(required = false) String codigo,
                                                                      @RequestParam(required = false) String nombre,
                                                                      @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(ordenMeritoService.buscarPuestos(codigo, nombre, empresa));
    }

    @Operation(summary = "Paso 6: evaluaciones del puesto (409 si no posee evaluaciones)")
    @GetMapping("/puestos/{idPuesto}/evaluaciones")
    public ResponseEntity<List<EvaluacionResponse>> evaluaciones(@PathVariable Integer idPuesto) {
        return ResponseEntity.ok(ordenMeritoService.listarEvaluaciones(idPuesto));
    }

    @Operation(summary = "Paso 7: emite el orden de mérito (sin 'evaluaciones' = TODAS)")
    @GetMapping("/puestos/{idPuesto}")
    public ResponseEntity<OrdenMeritoResponse> emitir(@PathVariable Integer idPuesto,
                                                      @RequestParam(required = false) List<Integer> evaluaciones) {
        return ResponseEntity.ok(ordenMeritoService.emitir(idPuesto, evaluaciones));
    }
}
