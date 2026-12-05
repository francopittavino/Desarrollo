package com.deso.capitalhumano.dto;

import com.deso.capitalhumano.domain.Empresa;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaResponse {
    private Integer id;
    private String nombre;

    public static EmpresaResponse desde(Empresa e) {
        return new EmpresaResponse(e.getId(), e.getNombre());
    }
}
