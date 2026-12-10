package com.deso.capitalhumano.dto.evaluacion;

import com.deso.capitalhumano.domain.Evaluacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Resumen de una evaluación: puesto, fecha y cantidad de candidatos y de cuestionarios completos (CU025, CU028). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluacionResponse {

    private Integer id;
    private Integer idPuesto;
    private String puesto;
    private String empresa;
    private LocalDateTime fechaCreacion;
    private int cantCandidatos;
    private long cantCompletos;

    /**
     * Convierte la entidad en el DTO de respuesta.
     *
     * @param e la evaluación
     * @return el DTO con sus datos
     */
    public static EvaluacionResponse desde(Evaluacion e) {
        return EvaluacionResponse.builder()
                .id(e.getId())
                .idPuesto(e.getPuesto().getId())
                .puesto(e.getPuesto().getNombre())
                .empresa(e.getPuesto().getEmpresa().getNombre())
                .fechaCreacion(e.getFechaCreacion())
                .cantCandidatos(e.getCuestionarios().size())
                .cantCompletos(e.getCantidadCompletos())
                .build();
    }
}
