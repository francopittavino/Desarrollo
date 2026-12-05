package com.deso.capitalhumano.domain.estado;

/** El candidato respondió todos los bloques; tiene resultados calculados. */
public class EstadoCompleto extends EstadoFinal {

    public static final String NOMBRE = "COMPLETO";

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
