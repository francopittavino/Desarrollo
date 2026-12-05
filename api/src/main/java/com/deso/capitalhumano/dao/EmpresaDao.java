package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de empresas. */
@Repository
public interface EmpresaDao extends JpaRepository<Empresa, Integer> {

    List<Empresa> findByActivoTrueOrderByNombreAsc();
}
