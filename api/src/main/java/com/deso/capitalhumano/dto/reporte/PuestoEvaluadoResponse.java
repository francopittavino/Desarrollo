package com.deso.capitalhumano.dto.reporte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU028 paso 4: Código, Nombre del puesto, Empresa, Candidatos y Evaluaciones completas. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuestoEvaluadoResponse {
    private Integer id;
    private String codigo;
    private String nombre;
    private String empresa;
    private long candidatos;
    private long evaluacionesCompletas;
}
