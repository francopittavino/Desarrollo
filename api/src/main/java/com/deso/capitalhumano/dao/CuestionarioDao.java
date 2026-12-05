package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Cuestionario;
import com.deso.capitalhumano.domain.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de cuestionarios (preguntas, respuestas y resultados se guardan en cascada). */
@Repository
public interface CuestionarioDao extends JpaRepository<Cuestionario, Integer> {

    /** CU001 3.A.2: cuestionarios del candidato con ese tipo y número de documento. */
    List<Cuestionario> findByCandidatoTipoDocAndCandidatoNroDoc(TipoDocumento tipoDoc, String nroDoc);
}
