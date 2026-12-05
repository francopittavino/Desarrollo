package com.deso.capitalhumano.service.autenticacion;

import lombok.Builder;
import lombok.Value;

/**
 * Sesión de un usuario autenticado. Para el consultor guarda su usuario (se usa en la auditoría);
 * para el candidato, el cuestionario que está completando.
 */
@Value
@Builder(toBuilder = true)
public class Sesion {
    String token;
    TipoAcceso tipo;
    /** Usuario del consultor, o "TIPO NRO" del documento del candidato. */
    String usuario;
    /** Nombre para mostrar en la pantalla principal. */
    String nombre;
    Integer idConsultor;
    Integer idCuestionario;
}
