package com.deso.capitalhumano.domain.estado;

/** Estuvo "Activo" más tiempo del permitido sin que el candidato lo comenzara. */
public class EstadoSinContestar extends EstadoFinal {

    public static final String NOMBRE = "SIN CONTESTAR";

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
