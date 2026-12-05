package com.deso.capitalhumano.service.auditoria;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Observador concreto: deja constancia de las bajas en el log de la aplicación. */
@Slf4j
@Component
public class LogBajasObserver implements ObservadorBaja {

    @Override
    public void notificarBaja(EventoBaja evento) {
        log.info("Baja lógica de {} {} ({}) realizada por {} el {}",
                evento.getEntidad(), evento.getIdEntidad(), evento.getDescripcion(),
                evento.getUsuario(), evento.getFechaHora());
    }
}
