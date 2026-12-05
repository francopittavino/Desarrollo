package com.deso.capitalhumano.dto.candidato;

import com.deso.capitalhumano.domain.Candidato;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoResponse {

    private Integer id;
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private String tipoDoc;
    private String nroDoc;

    public static CandidatoResponse desde(Candidato c) {
        return CandidatoResponse.builder()
                .id(c.getId())
                .nroCandidato(c.getNroCandidato())
                .apellido(c.getApellido())
                .nombre(c.getNombre())
                .tipoDoc(c.getTipoDoc().name())
                .nroDoc(c.getNroDoc())
                .build();
    }
}
