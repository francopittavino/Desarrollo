package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Puesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de puestos (las características del puesto se guardan en cascada con él). */
@Repository
public interface PuestoDao extends JpaRepository<Puesto, Integer> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByNombreIgnoreCaseAndEmpresaIdAndActivoTrue(String nombre, Integer idEmpresa);

    /** CU008 / CU028: búsqueda por código, nombre del puesto y empresa (criterio "contiene"). */
    @Query("""
            SELECT p FROM Puesto p JOIN FETCH p.empresa e
            WHERE p.activo = true
              AND UPPER(p.codigo) LIKE CONCAT('%', :codigo, '%')
              AND UPPER(p.nombre) LIKE CONCAT('%', :nombre, '%')
              AND UPPER(e.nombre) LIKE CONCAT('%', :empresa, '%')
            ORDER BY p.nombre, e.nombre
            """)
    List<Puesto> buscar(@Param("codigo") String codigo,
                        @Param("nombre") String nombre,
                        @Param("empresa") String empresa);
}
