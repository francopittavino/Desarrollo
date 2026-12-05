package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.RegistroAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** DAO de los registros de auditoría. */
@Repository
public interface RegistroAuditoriaDao extends JpaRepository<RegistroAuditoria, Integer> {
}
