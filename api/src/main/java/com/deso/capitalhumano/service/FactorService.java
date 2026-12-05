package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.CompetenciaDao;
import com.deso.capitalhumano.dao.FactorDao;
import com.deso.capitalhumano.domain.Competencia;
import com.deso.capitalhumano.domain.Factor;
import com.deso.capitalhumano.dto.competencia.FactorRequest;
import com.deso.capitalhumano.dto.competencia.FactorResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CU016 Gestión de factores (búsqueda) y CU017 Dar de alta factor. */
@Service
@RequiredArgsConstructor
public class FactorService {

    public static final int MAX_CODIGO = 20;
    public static final int MAX_NOMBRE = 100;
    public static final int MAX_DESCRIPCION = 300;

    private final FactorDao factorDao;
    private final CompetenciaDao competenciaDao;

    /** CU016 paso 3: por nombre de competencia y de factor, ordenado por nombre de factor. */
    @Transactional(readOnly = true)
    public List<FactorResponse> buscar(String competencia, String nombre) {
        return factorDao.buscar(Validador.mayusculas(competencia), Validador.mayusculas(nombre)).stream()
                .map(FactorResponse::desde)
                .toList();
    }

    /** Factores activos de una competencia, ordenados por número de orden (combos de CU017 y CU021). */
    @Transactional(readOnly = true)
    public List<FactorResponse> listarPorCompetencia(Integer idCompetencia) {
        if (!competenciaDao.existsById(idCompetencia)) {
            throw RecursoNoEncontradoException.de("una competencia", idCompetencia);
        }
        return factorDao.findByCompetenciaIdAndActivoTrueOrderByNroOrdenAsc(idCompetencia).stream()
                .map(FactorResponse::desde)
                .toList();
    }

    /** CU017. */
    @Transactional
    public FactorResponse crear(FactorRequest request) {
        String codigo = Validador.mayusculas(request.getCodigo());
        String nombre = Validador.mayusculas(request.getNombre());
        String descripcion = Validador.mayusculas(request.getDescripcion());
        Optional<Competencia> competencia = Optional.ofNullable(request.getIdCompetencia())
                .flatMap(competenciaDao::findById)
                .filter(Competencia::isActivo);

        Validador v = new Validador()
                .obligatorio(codigo, "Código")
                .obligatorio(nombre, "Nombre")
                .obligatorio(descripcion, "Descripción")
                .obligatorio(request.getIdCompetencia(), "Competencia")
                .obligatorio(request.getNroOrden(), "Nro de orden")
                .largoMaximo(codigo, MAX_CODIGO, "Código")
                .largoMaximo(nombre, MAX_NOMBRE, "Nombre")
                .largoMaximo(descripcion, MAX_DESCRIPCION, "Descripción");
        v.error(request.getIdCompetencia() != null && competencia.isEmpty(), "La competencia seleccionada no existe")
                .error(request.getNroOrden() != null && request.getNroOrden() < 1, "El número de orden debe ser mayor a 0")
                .validar();

        // 2.B: el código y/o nombre ya existe; 2.C: el número de orden ya existe en la competencia
        List<String> conflictos = new ArrayList<>();
        if (factorDao.existsByCodigoIgnoreCase(codigo)) {
            conflictos.add("Ya existe un factor con el código " + codigo);
        }
        if (factorDao.existsByCompetenciaIdAndNombreIgnoreCaseAndActivoTrue(request.getIdCompetencia(), nombre)) {
            conflictos.add("Ya existe un factor con el nombre " + nombre + " en la competencia seleccionada");
        }
        if (factorDao.existsByCompetenciaIdAndNroOrdenAndActivoTrue(request.getIdCompetencia(), request.getNroOrden())) {
            conflictos.add("El número de orden " + request.getNroOrden() + " ya existe para la competencia seleccionada");
        }
        if (!conflictos.isEmpty()) {
            throw new ConflictoException(conflictos);
        }

        Factor factor = Factor.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .competencia(competencia.orElseThrow())
                .nroOrden(request.getNroOrden())
                .build();
        return FactorResponse.desde(factorDao.save(factor));
    }
}
