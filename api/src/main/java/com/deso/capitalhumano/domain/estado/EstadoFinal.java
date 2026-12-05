package com.deso.capitalhumano.domain.estado;

import com.deso.capitalhumano.domain.Cuestionario;
import com.deso.capitalhumano.exception.EstadoInvalidoException;

import java.time.LocalDateTime;

/** Comportamiento común de los estados finales (Completo, Incompleto, Sin Contestar): no admiten cambios. */
public abstract class EstadoFinal implements EstadoCuestionario {

    @Override
    public void iniciar(Cuestionario c, LocalDateTime ahora) {
        throw new EstadoInvalidoException("El cuestionario está " + getNombre() + " y no se puede iniciar");
    }

    @Override
    public void responder(Cuestionario c) {
        throw new EstadoInvalidoException("El cuestionario está " + getNombre() + " y no se puede responder");
    }

    @Override
    public void finalizar(Cuestionario c, LocalDateTime ahora) {
        throw new EstadoInvalidoException("El cuestionario ya está " + getNombre());
    }

    @Override
    public boolean verificarVencimiento(Cuestionario c, LocalDateTime ahora, int diasMaxActivo) {
        return false;
    }

    @Override
    public boolean esVigente() {
        return false;
    }
}
