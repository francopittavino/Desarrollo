package com.deso.capitalhumano.dto.evaluacion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** CU025 paso 12 ("Finalizar"): puesto y candidatos con la clave que se les mostró. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearEvaluacionRequest {

    private Integer idPuesto;

    @Builder.Default
    private List<CandidatoClave> candidatos = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidatoClave {
        private Integer idCandidato;
        private String clave;
    }
}
