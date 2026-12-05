package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.FactorDao;
import com.deso.capitalhumano.dao.OpcionRespuestaDao;
import com.deso.capitalhumano.dao.PreguntaDao;
import com.deso.capitalhumano.domain.Factor;
import com.deso.capitalhumano.domain.ItemOpcionDeRespuesta;
import com.deso.capitalhumano.domain.OpcionDeRespuesta;
import com.deso.capitalhumano.domain.Pregunta;
import com.deso.capitalhumano.dto.pregunta.PreguntaRequest;
import com.deso.capitalhumano.dto.pregunta.PreguntaResponse;
import com.deso.capitalhumano.dto.pregunta.PreguntaResumenResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import com.deso.capitalhumano.service.auditoria.EventoBaja;
import com.deso.capitalhumano.service.auditoria.PublicadorBajas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** CU020 Gestionar, CU021 Dar de alta, CU022 Modificar y CU023 Dar de baja preguntas. */
@Service
@RequiredArgsConstructor
public class PreguntaService {

    public static final int MAX_NOMBRE = 200;
    public static final int MAX_ENUNCIADO = 500;
    public static final int MAX_DESCRIPCION = 300;
    /** CU021 obs.: las ponderaciones de las opciones de respuesta deben sumar 10 puntos. */
    public static final double SUMA_PONDERACIONES = 10.0;
    private static final double TOLERANCIA = 0.001;

    private final PreguntaDao preguntaDao;
    private final FactorDao factorDao;
    private final OpcionRespuestaDao opcionRespuestaDao;
    private final PublicadorBajas publicadorBajas;
    private final Clock reloj;

    // ======================= CU020 =======================

    /**
     * Paso 3: búsqueda por competencia, factor y nombre (criterio "contiene").
     * Se debe ingresar al menos uno de los criterios.
     */
    @Transactional(readOnly = true)
    public List<PreguntaResumenResponse> buscar(Integer idCompetencia, Integer idFactor, String nombre) {
        String nombreBuscado = Validador.mayusculas(nombre);
        if (idCompetencia == null && idFactor == null && nombreBuscado.isEmpty()) {
            throw new ValidacionException("Debe ingresar al menos uno de los criterios de búsqueda");
        }
        return preguntaDao.buscarPorCriterios(idCompetencia, idFactor, nombreBuscado).stream()
                .map(PreguntaResumenResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public PreguntaResponse obtener(Integer id) {
        return PreguntaResponse.desde(buscarActiva(id));
    }

    // ======================= CU021 =======================

    @Transactional
    public PreguntaResponse crear(PreguntaRequest request) {
        normalizar(request);
        Validador validador = validarCampos(request, true);
        Optional<Factor> factor = Optional.ofNullable(request.getIdFactor()).flatMap(factorDao::findById).filter(Factor::isActivo);
        if (request.getIdFactor() != null && request.getIdCompetencia() != null) {
            validador.error(factor.isEmpty(), "El factor seleccionado no existe")
                    .error(factor.isPresent() && !factor.get().getCompetencia().getId().equals(request.getIdCompetencia()),
                            "El factor seleccionado no pertenece a la competencia seleccionada");
        }
        OpcionDeRespuesta opcion = validarOpcionYPonderaciones(request, validador);
        validador.validar();
        verificarDuplicados(request.getIdFactor(), request.getNombre(), request.getEnunciado(), p -> true);

        Pregunta pregunta = Pregunta.builder()
                .factor(factor.orElseThrow())
                .opcionDeRespuesta(opcion)
                .nombre(request.getNombre())
                .enunciado(request.getEnunciado())
                .descripcion(request.getDescripcion())
                .build();
        pregunta.asignarPonderaciones(ponderacionesPorItem(request));
        return PreguntaResponse.desde(preguntaDao.save(pregunta));
    }

    // ======================= CU022 =======================

    /** La competencia y el factor son de solo lectura: se mantienen los de la pregunta. */
    @Transactional
    public PreguntaResponse modificar(Integer id, PreguntaRequest request) {
        Pregunta pregunta = buscarActiva(id);
        normalizar(request);
        Validador validador = validarCampos(request, false);
        OpcionDeRespuesta opcion = validarOpcionYPonderaciones(request, validador);
        validador.validar();
        verificarDuplicados(pregunta.getFactor().getId(), request.getNombre(), request.getEnunciado(),
                p -> !p.getId().equals(id));

        pregunta.setNombre(request.getNombre());
        pregunta.setEnunciado(request.getEnunciado());
        pregunta.setDescripcion(request.getDescripcion());
        pregunta.setOpcionDeRespuesta(opcion);
        pregunta.asignarPonderaciones(ponderacionesPorItem(request));
        return PreguntaResponse.desde(preguntaDao.save(pregunta));
    }

    // ======================= CU023 =======================

    /** Baja lógica y registro de auditoría (usuario, fecha y hora) a través del Observer. */
    @Transactional
    public void darDeBaja(Integer id, String usuario) {
        Pregunta pregunta = buscarActiva(id);
        pregunta.darDeBaja();
        preguntaDao.save(pregunta);
        publicadorBajas.notificar(EventoBaja.builder()
                .usuario(usuario)
                .entidad("PREGUNTA")
                .idEntidad(pregunta.getId())
                .descripcion(pregunta.getNombre())
                .fechaHora(LocalDateTime.now(reloj))
                .build());
    }

    // ======================= validaciones =======================

    /** 2.A (campos obligatorios) y 2.B (longitudes máximas). */
    private Validador validarCampos(PreguntaRequest r, boolean esAlta) {
        Validador v = new Validador();
        if (esAlta) {
            v.obligatorio(r.getIdCompetencia(), "Competencia").obligatorio(r.getIdFactor(), "Factor");
        }
        return v.obligatorio(r.getNombre(), "Nombre de pregunta")
                .obligatorio(r.getEnunciado(), "Pregunta")
                .obligatorio(r.getIdOpcionRespuesta(), "Opción de respuesta")
                .largoMaximo(r.getNombre(), MAX_NOMBRE, "Nombre de pregunta")
                .largoMaximo(r.getEnunciado(), MAX_ENUNCIADO, "Pregunta")
                .largoMaximo(r.getDescripcion(), MAX_DESCRIPCION, "Descripción");
    }

    /**
     * Observaciones del CU021: cada ítem de la opción de respuesta lleva una ponderación,
     * siempre 0 o positiva, y entre todas deben sumar 10 puntos.
     */
    private OpcionDeRespuesta validarOpcionYPonderaciones(PreguntaRequest r, Validador v) {
        if (r.getIdOpcionRespuesta() == null) {
            return null;
        }
        Optional<OpcionDeRespuesta> opcion = opcionRespuestaDao.findById(r.getIdOpcionRespuesta()).filter(OpcionDeRespuesta::isActivo);
        if (opcion.isEmpty()) {
            v.error(true, "La opción de respuesta seleccionada no existe");
            return null;
        }
        Map<Integer, Double> valores = ponderacionesPorItem(r);
        List<ItemOpcionDeRespuesta> items = opcion.get().getItemsActivos();
        if (items.stream().anyMatch(i -> valores.get(i.getId()) == null)) {
            v.obligatorio((Object) null, "Ponderación de cada opción");
            return opcion.get();
        }
        double suma = items.stream().mapToDouble(i -> valores.get(i.getId())).sum();
        v.error(items.stream().anyMatch(i -> valores.get(i.getId()) < 0), "Las ponderaciones deben ser 0 o positivas")
                .error(Math.abs(suma - SUMA_PONDERACIONES) > TOLERANCIA,
                        String.format(Locale.ROOT, "Las ponderaciones de las opciones de respuesta deben sumar 10 puntos (suman %.2f)", suma));
        return opcion.get();
    }

    /** 2.C - Observación (1): no puede repetirse ni el nombre ni la pregunta en el mismo factor. */
    private void verificarDuplicados(Integer idFactor, String nombre, String enunciado, Predicate<Pregunta> considerar) {
        List<Pregunta> existentes = preguntaDao.findByFactorIdAndActivoTrue(idFactor).stream().filter(considerar).toList();
        List<String> errores = new ArrayList<>();
        if (existentes.stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre))) {
            errores.add("Ya existe una pregunta con ese nombre para la competencia y factor seleccionados");
        }
        if (existentes.stream().anyMatch(p -> p.getEnunciado().equalsIgnoreCase(enunciado))) {
            errores.add("Ya existe una pregunta con ese enunciado para la competencia y factor seleccionados");
        }
        if (!errores.isEmpty()) {
            throw new ConflictoException(errores);
        }
    }

    private static Map<Integer, Double> ponderacionesPorItem(PreguntaRequest r) {
        return Optional.ofNullable(r.getPonderaciones()).orElse(List.of()).stream()
                .filter(p -> p.getIdItem() != null && p.getValor() != null)
                .collect(Collectors.toMap(PreguntaRequest.Ponderacion::getIdItem, PreguntaRequest.Ponderacion::getValor, (a, b) -> b));
    }

    private static void normalizar(PreguntaRequest r) {
        r.setNombre(Validador.mayusculas(r.getNombre()));
        r.setEnunciado(Validador.mayusculas(r.getEnunciado()));
        r.setDescripcion(Validador.mayusculasOpcional(r.getDescripcion()));
    }

    private Pregunta buscarActiva(Integer id) {
        return preguntaDao.findById(id)
                .filter(Pregunta::isActivo)
                .orElseThrow(() -> RecursoNoEncontradoException.de("una pregunta", id));
    }
}
