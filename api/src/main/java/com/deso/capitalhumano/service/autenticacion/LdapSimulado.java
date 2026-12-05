package com.deso.capitalhumano.service.autenticacion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Simulación del LDAP: acepta cualquier usuario con la contraseña configurada en
 * app.ldap.password. Que el usuario exista como consultor lo verifica la estrategia.
 */
@Component
public class LdapSimulado implements ServicioLdap {

    private final String password;

    public LdapSimulado(@Value("${app.ldap.password}") String password) {
        this.password = password;
    }

    @Override
    public boolean validarCredenciales(String usuario, String password) {
        return usuario != null && this.password.equals(password);
    }
}
