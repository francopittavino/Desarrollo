package com.deso.capitalhumano.service.auditoria;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Patrón Observer (Observable): conoce a sus observadores y les avisa cada vez que se da de
 * baja una entidad. Los servicios que hacen bajas solo publican el evento: no saben quién lo
 * procesa (auditoría, log, etc.). Spring registra como observadores a todos los beans que
 * implementan {@link ObservadorBaja}.
 */
@Component
public class PublicadorBajas {

    private final List<ObservadorBaja> observadores = new ArrayList<>();

    public PublicadorBajas(List<ObservadorBaja> observadores) {
        this.observadores.addAll(observadores);
    }

    public void agregarObservador(ObservadorBaja observador) {
        observadores.add(observador);
    }

    public void quitarObservador(ObservadorBaja observador) {
        observadores.remove(observador);
    }

    public void notificar(EventoBaja evento) {
        observadores.forEach(o -> o.notificarBaja(evento));
    }
}
