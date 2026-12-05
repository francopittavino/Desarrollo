package com.deso.capitalhumano.dto.candidato;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU006 paso 4: estadística de la importación. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoImportacionResponse {
    private int creados;
    private int actualizados;
    private int eliminados;
}
