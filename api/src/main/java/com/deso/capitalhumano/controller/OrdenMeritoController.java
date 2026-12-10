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

/** CU028 Emitir orden de mérito de un puesto. */
@Tag(name = "CU028 - Emitir orden de mérito")
@RestController
@RequestMapping("/api/orden-merito")
@RequiredArgsConstructor
public class OrdenMeritoController {

    private final OrdenMeritoService ordenMeritoService;

    /**
     * Pasos 3 y 4.
     *
     * @param codigo  código del puesto (contiene)
     * @param nombre  nombre del puesto (contiene)
     * @param empresa nombre de la empresa (contiene)
     * @return 200 con los puestos; 400 si no se ingresó ningún criterio
     */
    @Operation(summary = "Pasos 3-4: puestos con cantidad de candidatos y evaluaciones completas (al menos un criterio)")
    @GetMapping("/puestos")
    public ResponseEntity<List<PuestoEvaluadoResponse>> buscarPuestos(@RequestParam(required = false) String codigo,
                                                                      @RequestParam(required = false) String nombre,
                                                                      @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(ordenMeritoService.buscarPuestos(codigo, nombre, empresa));
    }

    /**
     * Paso 6.
     *
     * @param idPuesto id del puesto
     * @return 200 con las evaluaciones del puesto; 409 si no tiene
     */
    @Operation(summary = "Paso 6: evaluaciones del puesto (409 si no posee evaluaciones)")
    @GetMapping("/puestos/{idPuesto}/evaluaciones")
    public ResponseEntity<List<EvaluacionResponse>> evaluaciones(@PathVariable Integer idPuesto) {
        return ResponseEntity.ok(ordenMeritoService.listarEvaluaciones(idPuesto));
    }

    /**
     * Paso 7.
     *
     * @param idPuesto     id del puesto
     * @param evaluaciones ids de las evaluaciones a incluir; sin valor se toman todas
     * @return 200 con el orden de mérito
     */
    @Operation(summary = "Paso 7: emite el orden de mérito (sin 'evaluaciones' = TODAS)")
    @GetMapping("/puestos/{idPuesto}")
    public ResponseEntity<OrdenMeritoResponse> emitir(@PathVariable Integer idPuesto,
                                                      @RequestParam(required = false) List<Integer> evaluaciones) {
        return ResponseEntity.ok(ordenMeritoService.emitir(idPuesto, evaluaciones));
    }
}
