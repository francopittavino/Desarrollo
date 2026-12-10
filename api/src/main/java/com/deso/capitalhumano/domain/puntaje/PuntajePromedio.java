package com.deso.capitalhumano.domain.puntaje;

/**
 * Compuesto del patrón Composite cuyo puntaje es el promedio de sus hijos. Se usa para:
 * <ul>
 *   <li>una <b>competencia</b>: promedio de los puntajes de sus factores evaluados (CU026 obs. 3);</li>
 *   <li>el <b>cuestionario</b>: promedio de los puntajes de sus competencias (puntaje total del CU028).</li>
 * </ul>
 * Sin hijos el puntaje es 0.
 */
public class PuntajePromedio extends PuntajeCompuesto {

    /** {@inheritDoc} Promedio de los puntajes de los hijos. */
    @Override
    public double calcularPuntaje() {
        return getHijos().isEmpty() ? 0 : sumarHijos() / getHijos().size();
    }
}
