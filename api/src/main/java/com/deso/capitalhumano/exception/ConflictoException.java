package com.deso.capitalhumano.exception;

import lombok.Getter;

import java.util.List;

/**
 * La operación choca con el estado actual de los datos: código o nombre ya existente,
 * candidatos con cuestionarios activos, etc. (se responde 409 Conflict).
 */
@Getter
public class ConflictoException extends RuntimeException {

    private final List<String> errores;

    public ConflictoException(List<String> errores) {
        super(String.join(". ", errores));
        this.errores = List.copyOf(errores);
    }

    public ConflictoException(String error) {
        this(List.of(error));
    }
}
