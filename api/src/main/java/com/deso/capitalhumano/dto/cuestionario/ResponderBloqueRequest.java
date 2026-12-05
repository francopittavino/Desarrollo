package com.deso.capitalhumano.dto.cuestionario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** CU026 paso 5: opción elegida para cada pregunta del bloque. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponderBloqueRequest {

    private Integer nroBloque;

    @Builder.Default
    private List<Respuesta> respuestas = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Respuesta {
        private Integer idPreguntaCuestionario;
        private Integer idItem;
    }
}
