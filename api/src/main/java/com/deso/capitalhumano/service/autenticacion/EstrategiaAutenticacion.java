package com.deso.capitalhumano.service.autenticacion;

import com.deso.capitalhumano.dto.autenticacion.LoginRequest;

/**
 * Patrón Strategy: cada tipo de acceso del CU001 tiene su propio algoritmo de autenticación.
 * {@link AutenticacionService} elige la estrategia según el tipo de acceso seleccionado.
 */
public interface EstrategiaAutenticacion {

    TipoAcceso getTipo();

    /**
     * Valida las credenciales y devuelve los datos de la sesión (sin token).
     *
     * @throws com.deso.capitalhumano.exception.NoAutenticadoException si los datos no son válidos
     */
    Sesion autenticar(LoginRequest request);
}
