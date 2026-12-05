package com.deso.capitalhumano.dto.puesto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * CU009: código, nombre, descripción, empresa y características del puesto
 * (competencias con la ponderación deseada en cada una).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuestoRequest {

    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer idEmpresa;

    @Builder.Default
    private List<Caracteristica> caracteristicas = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Caracteristica {
        private Integer idCompetencia;
        private Double ponderacion;
    }
}
