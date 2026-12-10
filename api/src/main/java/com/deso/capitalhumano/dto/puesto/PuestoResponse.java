package com.deso.capitalhumano.dto.puesto;

import com.deso.capitalhumano.domain.Puesto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Puesto con su empresa y sus características (competencia y ponderación mínima) (CU009). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuestoResponse {

    private Integer id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer idEmpresa;
    private String empresa;
    private List<Caracteristica> caracteristicas;

    /** Competencia del puesto con su ponderación mínima. */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Caracteristica {
        private Integer idCompetencia;
        private String competencia;
        private Double ponderacionMinima;
    }

    /**
     * Convierte la entidad en el DTO de respuesta.
     *
     * @param p el puesto
     * @return el DTO con sus datos
     */
    public static PuestoResponse desde(Puesto p) {
        return PuestoResponse.builder()
                .id(p.getId())
                .codigo(p.getCodigo())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .idEmpresa(p.getEmpresa().getId())
                .empresa(p.getEmpresa().getNombre())
                .caracteristicas(p.getCaracteristicas().stream()
                        .map(c -> new Caracteristica(c.getCompetencia().getId(), c.getCompetencia().getNombre(), c.getPonderacionMinima()))
                        .toList())
                .build();
    }
}
