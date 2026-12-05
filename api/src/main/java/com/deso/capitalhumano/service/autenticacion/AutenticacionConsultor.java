package com.deso.capitalhumano.service.autenticacion;

import com.deso.capitalhumano.dao.ConsultorDao;
import com.deso.capitalhumano.domain.Consultor;
import com.deso.capitalhumano.dto.autenticacion.LoginRequest;
import com.deso.capitalhumano.exception.NoAutenticadoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** CU001 pasos 4 a 6: "Ingresar como usuario consultor". */
@Component
@RequiredArgsConstructor
public class AutenticacionConsultor implements EstrategiaAutenticacion {

    /** Requerimiento especial del CU001: longitudes máximas definidas por el LDAP. */
    static final int MAX_USUARIO = 15;
    static final int MAX_PASSWORD = 20;
    static final String ERROR = "El usuario o la contraseña no son válidos";

    private final ServicioLdap ldap;
    private final ConsultorDao consultorDao;

    @Override
    public TipoAcceso getTipo() {
        return TipoAcceso.CONSULTOR;
    }

    @Override
    @Transactional(readOnly = true)
    public Sesion autenticar(LoginRequest request) {
        // El identificador de usuario se ingresa SIEMPRE en mayúsculas
        String usuario = request.getUsuario() == null ? "" : request.getUsuario().trim().toUpperCase();
        String password = request.getPassword() == null ? "" : request.getPassword();
        if (usuario.isEmpty() || password.isEmpty() || usuario.length() > MAX_USUARIO || password.length() > MAX_PASSWORD
                || !ldap.validarCredenciales(usuario, password)) {
            throw new NoAutenticadoException(ERROR);
        }
        Consultor consultor = consultorDao.findByUsuarioAndActivoTrue(usuario)
                .orElseThrow(() -> new NoAutenticadoException(ERROR));
        return Sesion.builder()
                .tipo(TipoAcceso.CONSULTOR)
                .usuario(consultor.getUsuario())
                .nombre(consultor.getNombre() + " " + consultor.getApellido())
                .idConsultor(consultor.getId())
                .build();
    }
}
