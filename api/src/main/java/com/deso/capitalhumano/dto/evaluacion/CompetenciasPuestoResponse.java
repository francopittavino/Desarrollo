package com.deso.capitalhumano.dto.evaluacion;

import com.deso.capitalhumano.domain.Puesto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CU025 paso 9: competencias del puesto con la ponderación requerida. Si "noEvaluables" no
 * está vacía se da el flujo 9.A (el puesto no se puede evaluar).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetenciasPuestoResponse {

    private Integer idPuesto;
    private String codigo;
    private String puesto;
    private String empresa;
    private List<Competencia> competencias;
    private List<String> noEvaluables;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Competencia {
        private Integer idCompetencia;
        private String nombre;
        private Double ponderacionMinima;
        private boolean evaluable;
    }

    public static CompetenciasPuestoResponse desde(Puesto p) {
        return CompetenciasPuestoResponse.builder()
                .idPuesto(p.getId())
                .codigo(p.getCodigo())
                .puesto(p.getNombre())
                .empresa(p.getEmpresa().getNombre())
                .competencias(p.getCaracteristicas().stream()
                        .map(c -> new Competencia(c.getCompetencia().getId(), c.getCompetencia().getNombre(),
                                c.getPonderacionMinima(), c.getCompetencia().puedeEvaluarse()))
                        .toList())
                .noEvaluables(p.getCompetenciasNoEvaluables())
                .build();
    }
}
