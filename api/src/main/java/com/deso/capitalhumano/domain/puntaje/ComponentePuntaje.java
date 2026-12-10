package com.deso.capitalhumano.domain.puntaje;

/**
 * Patrón Composite - <b>Componente</b>: declara la operación común a los puntajes simples y compuestos.
 * <p>
 * El puntaje de un cuestionario (CU026 obs. 3, usado en el CU028) es una jerarquía todo-parte:
 * el cuestionario se compone de competencias, cada competencia de factores y cada factor de las
 * respuestas elegidas por el candidato. Con este patrón el cliente calcula el puntaje de cualquier
 * nivel con la misma operación, sin distinguir si es una hoja o un compuesto.
 * </p>
 *
 * @see PuntajeSimple
 * @see PuntajeCompuesto
 */
public abstract class ComponentePuntaje {

    /**
     * Calcula el puntaje de este componente (sin redondear).
     *
     * @return el puntaje obtenido
     */
    public abstract double calcularPuntaje();
}
