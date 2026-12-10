package com.deso.capitalhumano.domain.puntaje;

/**
 * Compuesto del patrón Composite para un factor: sus hijos son las respuestas del candidato a las
 * preguntas del factor. Según el CU026 obs. 3, el puntaje del factor es la suma de las ponderaciones
 * elegidas dividida por la cantidad de preguntas por factor.
 */
public class PuntajeFactor extends PuntajeCompuesto {

    private final int preguntasPorFactor;

    /**
     * @param preguntasPorFactor cantidad de preguntas que se toman de cada factor (divisor)
     */
    public PuntajeFactor(int preguntasPorFactor) {
        if (preguntasPorFactor <= 0) {
            throw new IllegalArgumentException("La cantidad de preguntas por factor debe ser mayor a 0");
        }
        this.preguntasPorFactor = preguntasPorFactor;
    }

    /** {@inheritDoc} Suma de las ponderaciones elegidas / preguntas por factor. */
    @Override
    public double calcularPuntaje() {
        return sumarHijos() / preguntasPorFactor;
    }
}
