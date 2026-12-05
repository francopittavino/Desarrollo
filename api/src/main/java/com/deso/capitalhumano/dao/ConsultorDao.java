package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Consultor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** DAO de consultores. */
@Repository
public interface ConsultorDao extends JpaRepository<Consultor, Integer> {

    Optional<Consultor> findByUsuarioAndActivoTrue(String usuario);
}
