package com.deso.capitalhumano.service.autenticacion;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Administra las sesiones abiertas (token -> sesión) en memoria. */
@Service
public class SesionService {

    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();

    /** Registra la sesión con un token nuevo y la devuelve. */
    public Sesion abrir(Sesion datos) {
        Sesion sesion = datos.toBuilder().token(UUID.randomUUID().toString()).build();
        sesiones.put(sesion.getToken(), sesion);
        return sesion;
    }

    public Optional<Sesion> obtener(String token) {
        return Optional.ofNullable(token).map(sesiones::get);
    }

    public void cerrar(String token) {
        if (token != null) {
            sesiones.remove(token);
        }
    }
}
