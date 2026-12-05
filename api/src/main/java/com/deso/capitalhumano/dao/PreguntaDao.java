package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de preguntas (las ponderaciones se guardan en cascada con la pregunta). */
@Repository
public interface PreguntaDao extends JpaRepository<Pregunta, Integer> {

    /** Preguntas activas del factor: se usan para validar que no se repitan nombre ni enunciado. */
    List<Pregunta> findByFactorIdAndActivoTrue(Integer idFactor);

    /**
     * CU020: búsqueda por competencia, factor y nombre de pregunta (criterio "contiene").
     * Los ids en null no filtran.
     */
    @Query("""
            SELECT p FROM Pregunta p JOIN FETCH p.factor f JOIN FETCH f.competencia c
            WHERE p.activo = true
              AND (:idCompetencia IS NULL OR c.id = :idCompetencia)
              AND (:idFactor IS NULL OR f.id = :idFactor)
              AND UPPER(p.nombre) LIKE CONCAT('%', :nombre, '%')
            ORDER BY c.nombre, f.nombre, p.nombre
            """)
    List<Pregunta> buscarPorCriterios(@Param("idCompetencia") Integer idCompetencia,
                                      @Param("idFactor") Integer idFactor,
                                      @Param("nombre") String nombre);
}
