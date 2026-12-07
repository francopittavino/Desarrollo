package com.deso.capitalhumano.dto.autenticacion;

import com.deso.capitalhumano.service.autenticacion.TipoAcceso;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CU001: datos de ingreso. Para CONSULTOR se usan usuario y password; para CANDIDATO,
 * tipoDoc, nroDoc y clave (lo valida cada estrategia de autenticación).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotNull(message = "El tipo de acceso es obligatorio")
    private TipoAcceso tipoAcceso;

    private String usuario;
    private String password;
    private String tipoDoc;
    private String nroDoc;
    private String clave;
}
