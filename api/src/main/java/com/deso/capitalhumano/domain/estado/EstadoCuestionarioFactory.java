package com.deso.capitalhumano.domain.estado;

import java.util.Map;
import java.util.Optional;

/**
 * Patrón Factory: centraliza la creación de los estados del cuestionario. El cliente
 * (el converter de JPA o los propios estados) pide un estado por su nombre sin conocer
 * la clase concreta. Los estados no guardan información, así que se comparte una
 * única instancia de cada uno.
 */
public final class EstadoCuestionarioFactory {

    public static final EstadoCuestionario ACTIVO = new EstadoActivo();
    public static final EstadoCuestionario EN_PROCESO = new EstadoEnProceso();
    public static final EstadoCuestionario COMPLETO = new EstadoCompleto();
    public static final EstadoCuestionario INCOMPLETO = new EstadoIncompleto();
    public static final EstadoCuestionario SIN_CONTESTAR = new EstadoSinContestar();

    private static final Map<String, EstadoCuestionario> POR_NOMBRE = Map.of(
            EstadoActivo.NOMBRE, ACTIVO,
            EstadoEnProceso.NOMBRE, EN_PROCESO,
            EstadoCompleto.NOMBRE, COMPLETO,
            EstadoIncompleto.NOMBRE, INCOMPLETO,
            EstadoSinContestar.NOMBRE, SIN_CONTESTAR);

    private EstadoCuestionarioFactory() {
    }

    /** Reconstruye el estado a partir del valor persistido en cuestionario.estado. */
    public static EstadoCuestionario crear(String nombre) {
        return Optional.ofNullable(POR_NOMBRE.get(nombre))
                .orElseThrow(() -> new IllegalArgumentException("Estado de cuestionario desconocido: " + nombre));
    }
}
