package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.OpcionDeRespuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de opciones de respuesta (los ítems se guardan en cascada con la opción). */
@Repository
public interface OpcionRespuestaDao extends JpaRepository<OpcionDeRespuesta, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    /** CU024: búsqueda por nombre (criterio "contiene"; vacío devuelve todas). */
    List<OpcionDeRespuesta> findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
}
