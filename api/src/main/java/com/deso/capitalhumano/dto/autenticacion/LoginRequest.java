package com.deso.capitalhumano.dto.autenticacion;

import com.deso.capitalhumano.service.autenticacion.TipoAcceso;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CU001: datos de ingreso. Para CONSULTOR se usan usuario y password; para CANDIDATO,
 * tipoDoc, nroDoc y clave.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    private TipoAcceso tipoAcceso;
    private String usuario;
    private String password;
    private String tipoDoc;
    private String nroDoc;
    private String clave;
}
