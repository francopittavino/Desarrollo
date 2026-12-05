package com.deso.capitalhumano.dto.competencia;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU013: código, nombre, descripción y tipo (TECNICA / ACTITUDINAL) de la competencia. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetenciaRequest {
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipo;
}
