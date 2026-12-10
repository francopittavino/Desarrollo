package com.deso.capitalhumano.dto.competencia;

import com.deso.capitalhumano.domain.Competencia;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Datos de una competencia (CU012, CU013). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetenciaResponse {
    private Integer id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipo;

    /**
     * Convierte la entidad en el DTO de respuesta.
     *
     * @param c la competencia
     * @return el DTO con sus datos
     */
    public static CompetenciaResponse desde(Competencia c) {
        return CompetenciaResponse.builder()
                .id(c.getId())
                .codigo(c.getCodigo())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .tipo(c.getTipo().name())
                .build();
    }
}
