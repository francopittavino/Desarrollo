package com.deso.capitalhumano.domain.estado;

import com.deso.capitalhumano.domain.Cuestionario;
import com.deso.capitalhumano.exception.EstadoInvalidoException;

import java.time.Duration;
import java.time.LocalDateTime;

/** El candidato aceptó las instrucciones y está respondiendo los bloques. */
public class EstadoEnProceso implements EstadoCuestionario {

    public static final String NOMBRE = "EN PROCESO";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void iniciar(Cuestionario c, LocalDateTime ahora) {
        throw new EstadoInvalidoException("El cuestionario ya fue iniciado");
    }

    /** En proceso se puede responder: no hay nada que validar. */
    @Override
    public void responder(Cuestionario c) {
        // permitido
    }

    @Override
    public void finalizar(Cuestionario c, LocalDateTime ahora) {
        c.setFechaFin(ahora);
        c.cambiarEstado(EstadoCuestionarioFactory.COMPLETO, ahora);
    }

    /**
     * CU026 1.A y obs. (2): si (ahora - fecha del primer ingreso) supera el tiempo máximo,
     * o se superó la cantidad máxima de accesos, pasa a "Incompleto".
     */
    @Override
    public boolean verificarVencimiento(Cuestionario c, LocalDateTime ahora, int diasMaxActivo) {
        long minutos = Duration.between(c.getFechaInicio(), ahora).toMinutes();
        if (minutos > c.getTiempoMax() || c.superoAccesosMaximos()) {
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
