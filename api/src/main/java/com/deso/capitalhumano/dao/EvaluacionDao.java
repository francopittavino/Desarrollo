package com.deso.capitalhumano.dao;

import com.deso.capitalhumano.domain.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO de evaluaciones (los cuestionarios se guardan en cascada con la evaluación). */
@Repository
public interface EvaluacionDao extends JpaRepository<Evaluacion, Integer> {

    List<Evaluacion> findByPuestoIdOrderByFechaCreacionDesc(Integer idPuesto);
}
