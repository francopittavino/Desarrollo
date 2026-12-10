package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.autenticacion.LoginRequest;
import com.deso.capitalhumano.dto.autenticacion.SesionResponse;
import com.deso.capitalhumano.service.autenticacion.AutenticacionService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * CU001 Autenticar usuario: login de consultores y candidatos y cierre de sesión.
 * Es el único controller cuyo login no requiere token.
 */
@Tag(name = "CU001 - Autenticar usuario")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    /**
     * Inicia sesión con la estrategia que corresponde al tipo de acceso.
     *
     * @param request datos de ingreso (consultor: usuario y contraseña; candidato: documento y clave)
     * @return 200 con el token de sesión; 401 si los datos no son válidos
     */
    @Operation(summary = "Inicia sesión como consultor (usuario y contraseña) o como candidato (documento y clave)")
    @SecurityRequirements // no requiere token
    @PostMapping("/login")
    public ResponseEntity<SesionResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(autenticacionService.iniciarSesion(request));
    }

    /**
     * Cierra la sesión del token recibido.
     *
     * @param authorization header {@code Authorization: Bearer <token>}
     * @return 204 sin contenido
     */
    @Operation(summary = "Cierra la sesión actual")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Parameter(hidden = true) @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        autenticacionService.cerrarSesion(authorization.replaceFirst("^Bearer ", ""));
        return ResponseEntity.noContent().build();
    }
}
