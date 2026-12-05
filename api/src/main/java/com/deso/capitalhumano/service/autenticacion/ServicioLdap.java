package com.deso.capitalhumano.service.autenticacion;

/** LDAP de la organización contra el cual se validan los consultores (CU001 paso 5). */
public interface ServicioLdap {

    boolean validarCredenciales(String usuario, String password);
}
