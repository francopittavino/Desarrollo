package com.deso.capitalhumano.dto.pregunta;

import com.deso.capitalhumano.domain.Pregunta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;
import java.util.List;

/** Detalle de una pregunta con la grilla de ponderaciones (orden, descripción, ponderación). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaResponse {

    private Integer id;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private Integer idCompetencia;
    private String competencia;
    private Integer idFactor;
    private String factor;
    private Integer idOpcionRespuesta;
    private String opcionRespuesta;
    private List<Ponderacion> ponderaciones;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ponderacion {
        private Integer idItem;
        private Integer orden;
        private String descripcion;
        private Double valor;
    }

    public static PreguntaResponse desde(Pregunta p) {
        return PreguntaResponse.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .enunciado(p.getEnunciado())
                .descripcion(p.getDescripcion())
                .idCompetencia(p.getFactor().getCompetencia().getId())
                .competencia(p.getFactor().getCompetencia().getNombre())
                .idFactor(p.getFactor().getId())
                .factor(p.getFactor().getNombre())
                .idOpcionRespuesta(p.getOpcionDeRespuesta().getId())
                .opcionRespuesta(p.getOpcionDeRespuesta().getNombre())
                .ponderaciones(p.getPonderaciones().stream()
                        .map(pi -> Ponderacion.builder()
                                .idItem(pi.getItem().getId())
                                .orden(pi.getItem().getOrden())
                                .descripcion(pi.getItem().getDescripcion())
                                .valor(pi.getValor())
                                .build())
                        .sorted(Comparator.comparing(Ponderacion::getOrden))
                        .toList())
                .build();
    }
}
