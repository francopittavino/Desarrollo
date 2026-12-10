package com.deso.capitalhumano.dto.candidato;

import com.deso.capitalhumano.domain.Candidato;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Datos de un candidato para la búsqueda del CU025. */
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

    /**
     * Convierte la entidad en el DTO de respuesta.
     *
     * @param c el candidato
     * @return el DTO con sus datos
     */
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
