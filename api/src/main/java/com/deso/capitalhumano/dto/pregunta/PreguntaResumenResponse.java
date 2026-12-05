package com.deso.capitalhumano.dto.pregunta;

import com.deso.capitalhumano.domain.Pregunta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU020 paso 4: fila de la grilla de resultados (Competencia, Factor, Pregunta). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaResumenResponse {

    private Integer id;
    private String competencia;
    private String factor;
    private String nombre;

    public static PreguntaResumenResponse desde(Pregunta p) {
        return PreguntaResumenResponse.builder()
                .id(p.getId())
                .competencia(p.getFactor().getCompetencia().getNombre())
                .factor(p.getFactor().getNombre())
                .nombre(p.getNombre())
                .build();
    }
}
