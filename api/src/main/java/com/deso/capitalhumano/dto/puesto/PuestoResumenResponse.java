package com.deso.capitalhumano.dto.puesto;

import com.deso.capitalhumano.domain.Puesto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU008 paso 4: fila de la grilla (Código, Nombre del puesto, Empresa). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuestoResumenResponse {

    private Integer id;
    private String codigo;
    private String nombre;
    private String empresa;

    public static PuestoResumenResponse desde(Puesto p) {
        return new PuestoResumenResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getEmpresa().getNombre());
    }
}
