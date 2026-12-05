package com.deso.capitalhumano.exception;

import lombok.Getter;

import java.util.List;

/**
 * Datos ingresados inválidos (se responde 400 Bad Request). Lleva TODOS los errores encontrados,
 * porque los CU piden "un mensaje de error detallando TODAS las omisiones en las que se ha incurrido".
 */
@Getter
public class ValidacionException extends RuntimeException {

    private final List<String> errores;

    public ValidacionException(List<String> errores) {
        super(String.join(". ", errores));
        this.errores = List.copyOf(errores);
    }

    public ValidacionException(String error) {
        this(List.of(error));
    }
}
