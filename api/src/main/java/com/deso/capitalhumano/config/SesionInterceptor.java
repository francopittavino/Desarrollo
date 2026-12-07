package com.deso.capitalhumano.config;

import com.deso.capitalhumano.exception.NoAutenticadoException;
import com.deso.capitalhumano.exception.SinPermisoException;
import com.deso.capitalhumano.service.autenticacion.Sesion;
import com.deso.capitalhumano.service.autenticacion.SesionService;
import com.deso.capitalhumano.service.autenticacion.TipoAcceso;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * CU001 - Autorización: cada request a /api/** debe traer el token de sesión en el header
 * {@code Authorization: Bearer <token>}. Los endpoints /api/cuestionario/** son del candidato;
 * el resto, del consultor. La sesión queda disponible como atributo "sesion" del request.
 */
@Component
@RequiredArgsConstructor
public class SesionInterceptor implements HandlerInterceptor {

    public static final String ATRIBUTO_SESION = "sesion";
    private static final String PREFIJO = "Bearer ";

    private final SesionService sesionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // preflight de CORS
        }
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        Sesion sesion = sesionService.obtener(header != null && header.startsWith(PREFIJO) ? header.substring(PREFIJO.length()) : null)
                .orElseThrow(() -> new NoAutenticadoException("Debe iniciar sesión para continuar"));
        TipoAcceso requerido = request.getRequestURI().startsWith("/api/cuestionario") ? TipoAcceso.CANDIDATO : TipoAcceso.CONSULTOR;
        if (sesion.getTipo() != requerido && !request.getRequestURI().startsWith("/api/auth")) {
            throw new SinPermisoException("No tiene permisos para acceder a esta funcionalidad");
        }
        request.setAttribute(ATRIBUTO_SESION, sesion);
        return true;
    }
}
