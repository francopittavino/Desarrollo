package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Competencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de competencias. */
@Repository
public interface CompetenciaDao extends JpaRepository<Competencia, Integer> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByNombreIgnoreCase(String nombre);

    /** CU012: búsqueda por nombre (criterio "contiene"; vacío devuelve todas). */
    List<Competencia> findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
}
