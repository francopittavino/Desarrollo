package com.deso.capitalhumano.exception;

/**
 * El usuario inició sesión, pero su tipo de acceso no le permite usar la funcionalidad
 * (por ejemplo, un candidato que llama a un endpoint del consultor). Se responde 403 Forbidden.
 */
public class SinPermisoException extends RuntimeException {

    public SinPermisoException(String mensaje) {
        super(mensaje);
    }
}
