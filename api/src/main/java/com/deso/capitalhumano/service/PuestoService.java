package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.CompetenciaDao;
import com.deso.capitalhumano.dao.EmpresaDao;
import com.deso.capitalhumano.dao.PuestoDao;
import com.deso.capitalhumano.domain.Competencia;
import com.deso.capitalhumano.domain.Empresa;
import com.deso.capitalhumano.domain.Puesto;
import com.deso.capitalhumano.dto.EmpresaResponse;
import com.deso.capitalhumano.dto.puesto.PuestoRequest;
import com.deso.capitalhumano.dto.puesto.PuestoResponse;
import com.deso.capitalhumano.dto.puesto.PuestoResumenResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** CU008 Gestionar puestos (búsqueda) y CU009 Dar de alta puesto. */
@Service
@RequiredArgsConstructor
public class PuestoService {

    public static final int MAX_CODIGO = 20;
    public static final int MAX_NOMBRE = 100;
    public static final int MAX_DESCRIPCION = 300;
    public static final double PONDERACION_MIN = 0;
    public static final double PONDERACION_MAX = 10;

    private final PuestoDao puestoDao;
    private final EmpresaDao empresaDao;
    private final CompetenciaDao competenciaDao;

    @Transactional(readOnly = true)
    public List<EmpresaResponse> listarEmpresas() {
        return empresaDao.findByActivoTrueOrderByNombreAsc().stream().map(EmpresaResponse::desde).toList();
    }

    /** CU008 / CU025 / CU028: búsqueda por código, nombre y empresa (criterio "contiene"). */
    @Transactional(readOnly = true)
    public List<PuestoResumenResponse> buscar(String codigo, String nombre, String empresa) {
        return puestoDao.buscar(Validador.mayusculas(codigo), Validador.mayusculas(nombre), Validador.mayusculas(empresa))
                .stream()
                .map(PuestoResumenResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public PuestoResponse obtener(Integer id) {
        return puestoDao.findById(id)
                .filter(Puesto::isActivo)
                .map(PuestoResponse::desde)
                .orElseThrow(() -> RecursoNoEncontradoException.de("un puesto", id));
    }

    /** CU009. */
    @Transactional
    public PuestoResponse crear(PuestoRequest request) {
        String codigo = Validador.mayusculas(request.getCodigo());
        String nombre = Validador.mayusculas(request.getNombre());
        String descripcion = Validador.mayusculas(request.getDescripcion());
        List<PuestoRequest.Caracteristica> caracteristicas = Optional.ofNullable(request.getCaracteristicas()).orElse(List.of());
        Optional<Empresa> empresa = Optional.ofNullable(request.getIdEmpresa()).flatMap(empresaDao::findById).filter(Empresa::isActivo);

        // 2.A: TODOS los datos son obligatorios
        Validador v = new Validador()
                .obligatorio(codigo, "Código")
                .obligatorio(nombre, "Nombre del puesto")
                .obligatorio(descripcion, "Descripción")
                .obligatorio(request.getIdEmpresa(), "Empresa")
                .largoMaximo(codigo, MAX_CODIGO, "Código")
                .largoMaximo(nombre, MAX_NOMBRE, "Nombre del puesto")
                .largoMaximo(descripcion, MAX_DESCRIPCION, "Descripción");
        if (caracteristicas.isEmpty()) {
            v.obligatorio((Object) null, "Características del puesto (al menos una competencia)");
        }
        if (caracteristicas.stream().anyMatch(c -> c.getIdCompetencia() == null || c.getPonderacion() == null)) {
            v.obligatorio((Object) null, "Competencia y ponderación de cada característica");
        }
        v.error(request.getIdEmpresa() != null && empresa.isEmpty(), "La empresa seleccionada no existe");

        // Observaciones: ponderaciones entre 0 y 10; cada competencia una sola vez por puesto
        v.error(caracteristicas.stream().map(PuestoRequest.Caracteristica::getPonderacion).filter(Objects::nonNull)
                        .anyMatch(p -> p < PONDERACION_MIN || p > PONDERACION_MAX),
                "Las ponderaciones deben ser valores entre 0 y 10");
        List<Integer> idsCompetencias = caracteristicas.stream().map(PuestoRequest.Caracteristica::getIdCompetencia)
                .filter(Objects::nonNull).toList();
        v.error(new HashSet<>(idsCompetencias).size() != idsCompetencias.size(),
                "Cada competencia puede existir una sola vez para cada puesto");
        Map<Integer, Competencia> competencias = competenciaDao.findAllById(idsCompetencias).stream()
                .filter(Competencia::isActivo)
                .collect(Collectors.toMap(Competencia::getId, Function.identity()));
        v.error(!competencias.keySet().containsAll(idsCompetencias), "Alguna de las competencias seleccionadas no existe");
        v.validar();

        // 2.B: el código y/o nombre ya existen
        List<String> conflictos = new ArrayList<>();
        if (puestoDao.existsByCodigoIgnoreCase(codigo)) {
            conflictos.add("Ya existe un puesto con el código " + codigo);
        }
        if (puestoDao.existsByNombreIgnoreCaseAndEmpresaIdAndActivoTrue(nombre, request.getIdEmpresa())) {
            conflictos.add("Ya existe un puesto con el nombre " + nombre + " para la empresa seleccionada");
        }
        if (!conflictos.isEmpty()) {
            throw new ConflictoException(conflictos);
        }

        Puesto puesto = Puesto.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .empresa(empresa.orElseThrow())
                .build();
        caracteristicas.forEach(c -> puesto.agregarCaracteristica(competencias.get(c.getIdCompetencia()), c.getPonderacion()));
        return PuestoResponse.desde(puestoDao.save(puesto));
    }
}
