package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Candidato;
import com.deso.capitalhumano.domain.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** DAO de candidatos. */
@Repository
public interface CandidatoDao extends JpaRepository<Candidato, Integer> {

    Optional<Candidato> findByNroCandidato(String nroCandidato);

    Optional<Candidato> findByTipoDocAndNroDoc(TipoDocumento tipoDoc, String nroDoc);

    /** CU025 paso 3: búsqueda por apellido, nombre y número de candidato (criterio "contiene"). */
    @Query("""
            SELECT c FROM Candidato c
            WHERE c.activo = true
              AND UPPER(c.apellido) LIKE CONCAT('%', :apellido, '%')
              AND UPPER(c.nombre) LIKE CONCAT('%', :nombre, '%')
              AND UPPER(c.nroCandidato) LIKE CONCAT('%', :nroCandidato, '%')
            ORDER BY c.apellido, c.nombre
            """)
    List<Candidato> buscar(@Param("apellido") String apellido,
                           @Param("nombre") String nombre,
                           @Param("nroCandidato") String nroCandidato);
}
