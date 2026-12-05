package com.deso.capitalhumano.domain.estado;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Persiste el estado (objeto State) como su nombre en la columna cuestionario.estado. */
@Converter
public class EstadoCuestionarioConverter implements AttributeConverter<EstadoCuestionario, String> {

    @Override
    public String convertToDatabaseColumn(EstadoCuestionario estado) {
        return estado == null ? null : estado.getNombre();
    }

    @Override
    public EstadoCuestionario convertToEntityAttribute(String nombre) {
        return nombre == null ? null : EstadoCuestionarioFactory.crear(nombre);
    }
}
