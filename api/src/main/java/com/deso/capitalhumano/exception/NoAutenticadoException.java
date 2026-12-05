package com.deso.capitalhumano.exception;

/** Credenciales inválidas o sesión inexistente (se responde 401 Unauthorized). */
public class NoAutenticadoException extends RuntimeException {

    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
