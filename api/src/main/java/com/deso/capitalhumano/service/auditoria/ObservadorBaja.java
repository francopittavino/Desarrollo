package com.deso.capitalhumano.service.auditoria;

/** Patrón Observer (Observer): interfaz para ser notificado de las bajas lógicas. */
public interface ObservadorBaja {

    void notificarBaja(EventoBaja evento);
}
