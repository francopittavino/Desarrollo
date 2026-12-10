package com.deso.capitalhumano.dto;

import com.deso.capitalhumano.domain.Empresa;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Id y nombre de una empresa (selección en el CU009). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaResponse {
    private Integer id;
    private String nombre;

    /**
     * Convierte la entidad en el DTO de respuesta.
     *
     * @param e la empresa
     * @return el DTO con sus datos
     */
    public static EmpresaResponse desde(Empresa e) {
        return new EmpresaResponse(e.getId(), e.getNombre());
    }
}
