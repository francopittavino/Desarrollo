package com.deso.capitalhumano.dto.evaluacion;

import com.deso.capitalhumano.domain.Candidato;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU025 paso 11: Apellido, Nombre, Tipo documento, Nro documento y Clave de ingreso. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoClaveResponse {

    private Integer idCandidato;
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private String tipoDoc;
    private String nroDoc;
    private String clave;

    public static CandidatoClaveResponse desde(Candidato c, String clave) {
        return CandidatoClaveResponse.builder()
                .idCandidato(c.getId())
                .nroCandidato(c.getNroCandidato())
                .apellido(c.getApellido())
                .nombre(c.getNombre())
                .tipoDoc(c.getTipoDoc().name())
                .nroDoc(c.getNroDoc())
                .clave(clave)
                .build();
    }
}
