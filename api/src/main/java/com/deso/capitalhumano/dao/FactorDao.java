package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Factor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de factores. */
@Repository
public interface FactorDao extends JpaRepository<Factor, Integer> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCompetenciaIdAndNombreIgnoreCaseAndActivoTrue(Integer idCompetencia, String nombre);

    boolean existsByCompetenciaIdAndNroOrdenAndActivoTrue(Integer idCompetencia, Integer nroOrden);

    List<Factor> findByCompetenciaIdAndActivoTrueOrderByNroOrdenAsc(Integer idCompetencia);

    /** CU016: búsqueda por nombre de competencia y de factor, ordenada por nombre de factor. */
    @Query("""
            SELECT f FROM Factor f JOIN FETCH f.competencia c
            WHERE f.activo = true
              AND UPPER(c.nombre) LIKE CONCAT('%', :competencia, '%')
              AND UPPER(f.nombre) LIKE CONCAT('%', :nombre, '%')
            ORDER BY f.nombre
            """)
    List<Factor> buscar(@Param("competencia") String competencia, @Param("nombre") String nombre);
}
