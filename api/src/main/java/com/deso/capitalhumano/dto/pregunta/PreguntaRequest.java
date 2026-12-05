package com.deso.capitalhumano.dto.pregunta;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * CU021 / CU022: datos de la pregunta. En la modificación la competencia y el factor son de
 * solo lectura, por lo que se ignoran.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaRequest {

    private Integer idCompetencia;
    private Integer idFactor;
    private String nombre;
    /** El texto de la pregunta ("Pregunta" en la pantalla). */
    private String enunciado;
    private String descripcion;
    private Integer idOpcionRespuesta;

    /** Ponderación (editable) de cada ítem de la opción de respuesta seleccionada. */
    @Builder.Default
    private List<Ponderacion> ponderaciones = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ponderacion {
        private Integer idItem;
        private Double valor;
    }
}
