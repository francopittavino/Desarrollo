package com.deso.capitalhumano.dto.evaluacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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

    @NotNull(message = "La función o puesto es obligatorio")
    private Integer idPuesto;

    @Valid
    @NotEmpty(message = "Debe seleccionar uno o más candidatos")
    @Builder.Default
    private List<CandidatoClave> candidatos = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidatoClave {
        @NotNull(message = "Cada candidato debe indicar su id")
        private Integer idCandidato;

        @NotNull(message = "Cada candidato debe tener su clave de ingreso")
        private String clave;
    }
}
