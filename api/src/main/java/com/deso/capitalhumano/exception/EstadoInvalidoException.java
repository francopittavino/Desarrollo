package com.deso.capitalhumano.exception;

/** La operación no es válida para el estado actual del cuestionario (se responde 409 Conflict). */
public class EstadoInvalidoException extends RuntimeException {

    public EstadoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
