package com.deso.capitalhumano.dto.cuestionario;

import com.deso.capitalhumano.domain.PreguntaCuestionario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** CU026 paso 4: paso del wizard con las preguntas del bloque y sus opciones. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BloqueResponse {

    private int nroBloque;
    private int cantBloques;
    private List<Pregunta> preguntas;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pregunta {
        private Integer idPreguntaCuestionario;
        private Integer nroOrden;
        private String enunciado;
        private List<Opcion> opciones;

        public static Pregunta desde(PreguntaCuestionario pc) {
            return Pregunta.builder()
                    .idPreguntaCuestionario(pc.getId())
                    .nroOrden(pc.getNroOrden())
                    .enunciado(pc.getPregunta().getEnunciado())
                    .opciones(pc.getPregunta().getOpcionDeRespuesta().getItemsActivos().stream()
                            .map(i -> new Opcion(i.getId(), i.getDescripcion()))
                            .toList())
                    .build();
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Opcion {
        private Integer idItem;
        private String descripcion;
    }
}
