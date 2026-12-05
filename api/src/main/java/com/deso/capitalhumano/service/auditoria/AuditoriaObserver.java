package com.deso.capitalhumano.service.auditoria;

import com.deso.capitalhumano.dao.RegistroAuditoriaDao;
import com.deso.capitalhumano.domain.RegistroAuditoria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Observador concreto: CU023 requerimiento especial "Se debe generar un registro de auditoría
 * indicando el usuario que eliminó la pregunta y fecha y hora de dicha eliminación".
 */
@Component
@RequiredArgsConstructor
public class AuditoriaObserver implements ObservadorBaja {

    private final RegistroAuditoriaDao registroAuditoriaDao;

    @Override
    public void notificarBaja(EventoBaja evento) {
        registroAuditoriaDao.save(RegistroAuditoria.builder()
                .usuario(evento.getUsuario())
                .entidad(evento.getEntidad())
                .accion("BAJA " + evento.getIdEntidad() + " - " + evento.getDescripcion())
                .fechaHora(evento.getFechaHora())
                .build());
    }
}
