package com.deso.capitalhumano.dto.competencia;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU017: código, nombre, descripción, competencia y número de orden del factor. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FactorRequest {
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer idCompetencia;
    private Integer nroOrden;
}
