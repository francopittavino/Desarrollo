package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.EmpresaResponse;
import com.deso.capitalhumano.service.PuestoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Empresas: auxiliar del CU009 para elegir la empresa del puesto. */
@Tag(name = "Empresas")
@RestController
@RequestMapping("/api/empresas")
@RequiredArgsConstructor
public class EmpresaController {

    private final PuestoService puestoService;

    /** @return 200 con las empresas activas ordenadas por nombre */
    @Operation(summary = "Lista las empresas (selección de empresa en el alta de puesto)")
    @GetMapping
    public ResponseEntity<List<EmpresaResponse>> listar() {
        return ResponseEntity.ok(puestoService.listarEmpresas());
    }
}
