package com.deso.capitalhumano.dto.pregunta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * CU021 / CU022: datos de la pregunta. En la modificación la competencia y el factor son de
 * solo lectura, por lo que se ignoran (su obligatoriedad en el alta la valida PreguntaService).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaRequest {

    private Integer idCompetencia;
    private Integer idFactor;

    @NotBlank(message = "El nombre de pregunta es obligatorio")
    @Size(max = 200, message = "El nombre de pregunta admite hasta 200 caracteres")
    private String nombre;

    /** El texto de la pregunta ("Pregunta" en la pantalla). */
    @NotBlank(message = "La pregunta es obligatoria")
    @Size(max = 500, message = "La pregunta admite hasta 500 caracteres")
    private String enunciado;

    @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
    private String descripcion;

    @NotNull(message = "La opción de respuesta es obligatoria")
    private Integer idOpcionRespuesta;

    /** Ponderación (editable) de cada ítem de la opción de respuesta seleccionada. */
    @Valid
    @Builder.Default
    private List<Ponderacion> ponderaciones = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ponderacion {
        @NotNull(message = "Cada ponderación debe indicar el ítem")
        private Integer idItem;

        @PositiveOrZero(message = "Las ponderaciones deben ser 0 o positivas")
        private Double valor;
    }
}
