package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.EvaluacionDao;
import com.deso.capitalhumano.dao.PuestoDao;
import com.deso.capitalhumano.domain.Evaluacion;
import com.deso.capitalhumano.domain.OrdenMerito;
import com.deso.capitalhumano.domain.Puesto;
import com.deso.capitalhumano.dto.evaluacion.EvaluacionResponse;
import com.deso.capitalhumano.dto.reporte.OrdenMeritoResponse;
import com.deso.capitalhumano.dto.reporte.PuestoEvaluadoResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** CU028 - Emitir orden de mérito. */
@Service
@RequiredArgsConstructor
public class OrdenMeritoService {

    private final PuestoDao puestoDao;
    private final EvaluacionDao evaluacionDao;

    /**
     * Pasos 3 y 4: puestos que coinciden con los criterios (al menos uno), con la cantidad de
     * candidatos y de evaluaciones completas.
     */
    @Transactional(readOnly = true)
    public List<PuestoEvaluadoResponse> buscarPuestos(String codigo, String nombre, String empresa) {
        String c = Validador.mayusculas(codigo);
        String n = Validador.mayusculas(nombre);
        String e = Validador.mayusculas(empresa);
        if (c.isEmpty() && n.isEmpty() && e.isEmpty()) {
            throw new ValidacionException("Debe ingresar al menos uno de los criterios de búsqueda");
        }
        return puestoDao.buscar(c, n, e).stream().map(this::resumen).toList();
    }

    /** Paso 6: evaluaciones del puesto para elegir (o TODAS). 6.A si el puesto no posee evaluaciones. */
    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listarEvaluaciones(Integer idPuesto) {
        buscarPuesto(idPuesto);
        List<Evaluacion> evaluaciones = evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(idPuesto);
        if (evaluaciones.isEmpty()) {
            throw new ConflictoException("El puesto no posee evaluaciones");
        }
        return evaluaciones.stream().map(EvaluacionResponse::desde).toList();
    }

    /** Paso 7: emite el orden de mérito con las evaluaciones seleccionadas (vacío = TODAS). */
    @Transactional(readOnly = true)
    public OrdenMeritoResponse emitir(Integer idPuesto, List<Integer> idsEvaluaciones) {
        Puesto puesto = buscarPuesto(idPuesto);
        List<Evaluacion> todas = evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(idPuesto);
        if (todas.isEmpty()) {
            throw new ConflictoException("El puesto no posee evaluaciones");
        }
        Set<Integer> ids = new HashSet<>(Optional.ofNullable(idsEvaluaciones).orElse(List.of()));
        List<Evaluacion> seleccionadas = ids.isEmpty() ? todas
                : todas.stream().filter(ev -> ids.contains(ev.getId())).toList();
        if (seleccionadas.size() != (ids.isEmpty() ? todas.size() : ids.size())) {
            throw new ValidacionException("Alguna de las evaluaciones seleccionadas no corresponde al puesto");
        }
        String descripcion = seleccionadas.size() == todas.size() ? "TODAS"
                : seleccionadas.stream().map(ev -> "N° " + ev.getId()).collect(Collectors.joining(", "));
        return OrdenMeritoResponse.desde(new OrdenMerito(puesto, seleccionadas), descripcion);
    }

    private PuestoEvaluadoResponse resumen(Puesto p) {
        List<Evaluacion> evaluaciones = evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(p.getId());
        return PuestoEvaluadoResponse.builder()
                .id(p.getId())
                .codigo(p.getCodigo())
                .nombre(p.getNombre())
                .empresa(p.getEmpresa().getNombre())
                .candidatos(evaluaciones.stream().mapToLong(ev -> ev.getCuestionarios().size()).sum())
                .evaluacionesCompletas(evaluaciones.stream().mapToLong(Evaluacion::getCantidadCompletos).sum())
                .build();
    }

    private Puesto buscarPuesto(Integer idPuesto) {
        return puestoDao.findById(idPuesto)
                .filter(Puesto::isActivo)
                .orElseThrow(() -> RecursoNoEncontradoException.de("un puesto", idPuesto));
    }
}
