package com.deso.capitalhumano.exception;

/** El recurso pedido no existe (se responde 404 Not Found). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public static RecursoNoEncontradoException de(String entidad, Object id) {
        return new RecursoNoEncontradoException("No existe " + entidad + " con id " + id);
    }
}
