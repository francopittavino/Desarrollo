package com.deso.capitalhumano.service.auditoria;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/** Información que reciben los observadores cuando se da de baja lógicamente una entidad. */
@Value
@Builder
public class EventoBaja {
    String usuario;
    String entidad;
    Integer idEntidad;
    String descripcion;
    LocalDateTime fechaHora;
}
