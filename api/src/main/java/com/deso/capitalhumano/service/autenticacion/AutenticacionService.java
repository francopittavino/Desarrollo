package com.deso.capitalhumano.service.autenticacion;

import com.deso.capitalhumano.dto.autenticacion.LoginRequest;
import com.deso.capitalhumano.dto.autenticacion.SesionResponse;
import com.deso.capitalhumano.exception.ValidacionException;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * CU001 - Autenticar usuario. Contexto del patrón Strategy: Spring inyecta todas las
 * implementaciones de {@link EstrategiaAutenticacion} y se guardan en un mapa por tipo de acceso.
 */
@Service
public class AutenticacionService {

    private final Map<TipoAcceso, EstrategiaAutenticacion> estrategias = new EnumMap<>(TipoAcceso.class);
    private final SesionService sesionService;

    public AutenticacionService(List<EstrategiaAutenticacion> estrategias, SesionService sesionService) {
        estrategias.forEach(e -> this.estrategias.put(e.getTipo(), e));
        this.sesionService = sesionService;
    }

    public SesionResponse iniciarSesion(LoginRequest request) {
        EstrategiaAutenticacion estrategia = Optional.ofNullable(request.getTipoAcceso())
                .map(estrategias::get)
                .orElseThrow(() -> new ValidacionException("Debe seleccionar el tipo de acceso"));
        Sesion sesion = sesionService.abrir(estrategia.autenticar(request));
        return SesionResponse.desde(sesion);
    }

    public void cerrarSesion(String token) {
        sesionService.cerrar(token);
    }
}
