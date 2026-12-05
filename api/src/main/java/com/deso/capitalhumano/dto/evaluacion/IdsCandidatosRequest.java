package com.deso.capitalhumano.dto.evaluacion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** CU025: candidatos de la grilla "Candidatos a evaluar". */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdsCandidatosRequest {

    @Builder.Default
    private List<Integer> idsCandidatos = new ArrayList<>();
}
