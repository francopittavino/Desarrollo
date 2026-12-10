package com.deso.capitalhumano.domain.puntaje;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Patrón Composite - <b>Compuesto</b>: almacena a sus hijos (simples u otros compuestos) e implementa
 * la operación a partir de los puntajes de ellos. Cada subclase define cómo se combinan.
 *
 * @see PuntajeFactor
 * @see PuntajePromedio
 */
public abstract class PuntajeCompuesto extends ComponentePuntaje {

    private final List<ComponentePuntaje> hijos = new ArrayList<>();

    /**
     * Agrega un hijo a la composición.
     *
     * @param hijo puntaje simple o compuesto
     * @return este mismo compuesto, para encadenar llamadas
     */
    public PuntajeCompuesto agregar(ComponentePuntaje hijo) {
        hijos.add(hijo);
        return this;
    }

    /**
     * @return los hijos de la composición (solo lectura)
     */
    public List<ComponentePuntaje> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    /**
     * @return la suma de los puntajes de los hijos (recorre la composición en forma recursiva)
     */
    protected double sumarHijos() {
        return hijos.stream().mapToDouble(ComponentePuntaje::calcularPuntaje).sum();
    }
}
