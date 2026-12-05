package com.deso.capitalhumano.dto.competencia;

import com.deso.capitalhumano.domain.Competencia;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
