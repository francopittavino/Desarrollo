package com.deso.capitalhumano.domain.puntaje;

import lombok.Getter;

/**
 * Patrón Composite - <b>Simple</b> (hoja): un puntaje que no tiene hijos, por ejemplo la ponderación
 * de la opción que eligió el candidato en una pregunta, o el puntaje ya calculado de una competencia.
 */
@Getter
public class PuntajeSimple extends ComponentePuntaje {

    private final double valor;

    /**
     * @param valor puntaje fijo de la hoja
     */
    public PuntajeSimple(double valor) {
        this.valor = valor;
    }

    /** {@inheritDoc} En la hoja el puntaje es su propio valor. */
    @Override
    public double calcularPuntaje() {
        return valor;
    }
}
