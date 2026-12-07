package com.deso.capitalhumano.controller;

import com.deso.capitalhumano.dto.autenticacion.LoginRequest;
import com.deso.capitalhumano.dto.autenticacion.SesionResponse;
import com.deso.capitalhumano.service.autenticacion.AutenticacionService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "CU001 - Autenticar usuario")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    @Operation(summary = "Inicia sesión como consultor (usuario y contraseña) o como candidato (documento y clave)")
    @PostMapping("/login")
    public ResponseEntity<SesionResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(autenticacionService.iniciarSesion(request));
    }

    @Operation(summary = "Cierra la sesión actual")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        autenticacionService.cerrarSesion(authorization.replaceFirst("^Bearer ", ""));
        return ResponseEntity.noContent().build();
    }
}
