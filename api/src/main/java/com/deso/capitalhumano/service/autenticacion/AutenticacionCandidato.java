package com.deso.capitalhumano.service.autenticacion;

import com.deso.capitalhumano.dao.CuestionarioDao;
import com.deso.capitalhumano.domain.Candidato;
import com.deso.capitalhumano.domain.Cuestionario;
import com.deso.capitalhumano.domain.TipoDocumento;
import com.deso.capitalhumano.dto.autenticacion.LoginRequest;
import com.deso.capitalhumano.exception.NoAutenticadoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

/** CU001 flujo 3.A: "Realizar cuestionario" (tipo y número de documento y clave). */
@Component
@RequiredArgsConstructor
public class AutenticacionCandidato implements EstrategiaAutenticacion {

    static final String ERROR = "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato";

    private final CuestionarioDao cuestionarioDao;

    @Override
    public TipoAcceso getTipo() {
        return TipoAcceso.CANDIDATO;
    }

    /**
     * 3.A.2: existe un candidato con ese tipo y número de documento, con un cuestionario
     * activo o en proceso, y la clave corresponde a ese cuestionario.
     */
    @Override
    @Transactional(readOnly = true)
    public Sesion autenticar(LoginRequest request) {
        TipoDocumento tipoDoc = Arrays.stream(TipoDocumento.values())
                .filter(t -> t.name().equalsIgnoreCase(request.getTipoDoc()))
                .findFirst()
                .orElseThrow(() -> new NoAutenticadoException(ERROR));
        String nroDoc = normalizar(request.getNroDoc());
        String clave = normalizar(request.getClave());
        Cuestionario cuestionario = cuestionarioDao.findByCandidatoTipoDocAndCandidatoNroDoc(tipoDoc, nroDoc).stream()
                .filter(Cuestionario::estaVigente)
                .filter(c -> c.getClave().equals(clave))
                .findFirst()
                .orElseThrow(() -> new NoAutenticadoException(ERROR));
        Candidato candidato = cuestionario.getCandidato();
        return Sesion.builder()
                .tipo(TipoAcceso.CANDIDATO)
                .usuario(tipoDoc.name() + " " + nroDoc)
                .nombre(candidato.getNombre() + " " + candidato.getApellido())
                .idCuestionario(cuestionario.getId())
                .build();
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }
}
