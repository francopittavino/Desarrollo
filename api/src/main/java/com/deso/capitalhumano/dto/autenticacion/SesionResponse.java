package com.deso.capitalhumano.dto.autenticacion;

import com.deso.capitalhumano.service.autenticacion.Sesion;
import com.deso.capitalhumano.service.autenticacion.TipoAcceso;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Respuesta del login: el token a enviar en el header Authorization y los datos a mostrar. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SesionResponse {
    private String token;
    private TipoAcceso tipoAcceso;
    private String usuario;
    private String nombre;

    public static SesionResponse desde(Sesion sesion) {
        return SesionResponse.builder()
                .token(sesion.getToken())
                .tipoAcceso(sesion.getTipo())
                .usuario(sesion.getUsuario())
                .nombre(sesion.getNombre())
                .build();
    }
}
