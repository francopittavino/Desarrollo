package com.deso.capitalhumano.domain.estado;

/** Se superó el tiempo máximo o la cantidad máxima de accesos sin terminarlo. */
public class EstadoIncompleto extends EstadoFinal {

    public static final String NOMBRE = "INCOMPLETO";

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
