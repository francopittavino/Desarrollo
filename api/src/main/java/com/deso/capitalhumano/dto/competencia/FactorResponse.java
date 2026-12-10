package com.deso.capitalhumano.dto.competencia;

import com.deso.capitalhumano.domain.Factor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Datos de un factor con el id y nombre de su competencia (CU016, CU017). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FactorResponse {
    private Integer id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer nroOrden;
    private Integer idCompetencia;
    private String competencia;

    /**
     * Convierte la entidad en el DTO de respuesta.
     *
     * @param f el factor
     * @return el DTO con sus datos
     */
    public static FactorResponse desde(Factor f) {
        return FactorResponse.builder()
                .id(f.getId())
                .codigo(f.getCodigo())
                .nombre(f.getNombre())
                .descripcion(f.getDescripcion())
                .nroOrden(f.getNroOrden())
                .idCompetencia(f.getCompetencia().getId())
                .competencia(f.getCompetencia().getNombre())
                .build();
    }
}
