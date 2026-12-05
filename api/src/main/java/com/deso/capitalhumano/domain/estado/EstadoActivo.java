package com.deso.capitalhumano.domain.estado;

import com.deso.capitalhumano.domain.Cuestionario;
import com.deso.capitalhumano.exception.EstadoInvalidoException;

import java.time.LocalDateTime;

/** Cuestionario creado por el consultor (CU025) que el candidato todavía no empezó. */
public class EstadoActivo implements EstadoCuestionario {

    public static final String NOMBRE = "ACTIVO";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void iniciar(Cuestionario c, LocalDateTime ahora) {
        c.setFechaInicio(ahora);
        c.cambiarEstado(EstadoCuestionarioFactory.EN_PROCESO, ahora);
    }

    @Override
    public void responder(Cuestionario c) {
        throw new EstadoInvalidoException("Primero hay que aceptar las instrucciones del cuestionario");
    }

    @Override
    public void finalizar(Cuestionario c, LocalDateTime ahora) {
        throw new EstadoInvalidoException("El cuestionario todavía no fue iniciado");
    }

    /**
     * CU026 1.B: si estuvo "Activo" más días de los permitidos pasa a "Sin Contestar".
     * Si se superó la cantidad máxima de accesos pasa a "Incompleto" (precondición del CU026).
     */
    @Override
    public boolean verificarVencimiento(Cuestionario c, LocalDateTime ahora, int diasMaxActivo) {
        if (ahora.isAfter(c.getFechaCambioEstado().plusDays(diasMaxActivo))) {
            c.cambiarEstado(EstadoCuestionarioFactory.SIN_CONTESTAR, ahora);
            return true;
        }
        if (c.superoAccesosMaximos()) {
            c.cambiarEstado(EstadoCuestionarioFactory.INCOMPLETO, ahora);
            return true;
        }
        return false;
    }

    @Override
    public boolean esVigente() {
        return true;
    }
}
