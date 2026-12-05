package com.deso.capitalhumano.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Formato único de las respuestas de error: {"message": "...", "errores": [...]}.
 * "errores" solo aparece cuando hay más de un problema para mostrar (validaciones).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ErrorResponse {

    private String message;
    private List<String> errores;

    public ErrorResponse(String message) {
        this.message = message;
    }
}
