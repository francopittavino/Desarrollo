package com.deso.capitalhumano.service;

import com.deso.capitalhumano.config.ConfiguracionCuestionario;
import com.deso.capitalhumano.dao.CuestionarioDao;
import com.deso.capitalhumano.domain.*;
import com.deso.capitalhumano.domain.estado.EstadoCuestionarioFactory;
import com.deso.capitalhumano.dto.cuestionario.BloqueResponse;
import com.deso.capitalhumano.dto.cuestionario.EstadoCuestionarioResponse;
import com.deso.capitalhumano.dto.cuestionario.ResponderBloqueRequest;
import com.deso.capitalhumano.exception.EstadoInvalidoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** CU026 - Completar cuestionario. */
@Service
@RequiredArgsConstructor
public class CuestionarioService {

    static final String MSJ_INCOMPLETO = "Se superó el tiempo máximo o la cantidad máxima de accesos para completar el cuestionario. "
            + "El cuestionario quedó en estado Incompleto";
    static final String MSJ_SIN_CONTESTAR = "Se superó el tiempo máximo permitido para comenzar el cuestionario. "
            + "El cuestionario quedó en estado Sin Contestar";
    static final String MSJ_COMPLETO = "El cuestionario ha sido completado con éxito";

    private final CuestionarioDao cuestionarioDao;
    private final ConfiguracionCuestionario configuracion;
    private final Clock reloj;
    private final Random random = new SecureRandom();

    /**
     * Paso 1: el candidato ingresa (desde el CU001). Se registra el acceso y se verifican los
     * plazos (1.A, 1.B y cantidad máxima de accesos). Si el cuestionario ya estaba "En Proceso"
     * (1.C) la respuesta indica el bloque desde el cual continuar.
     */
    @Transactional
    public EstadoCuestionarioResponse ingresar(Integer idCuestionario) {
        Cuestionario c = buscar(idCuestionario);
        if (!c.estaVigente()) {
            return respuesta(c, "El cuestionario está en estado " + c.getNombreEstado() + " y no puede completarse");
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        c.registrarAcceso(ahora);
        boolean vencido = c.verificarVencimiento(ahora, configuracion.getDiasMaxActivo());
        cuestionarioDao.save(c);
        return respuesta(c, vencido ? mensajeVencimiento(c) : null);
    }

    /**
     * Paso 3: el candidato aceptó las instrucciones. Se toman al azar 2 preguntas por cada factor
     * (con al menos 2 preguntas) de cada competencia del puesto, se mezclan, se agrupan en bloques,
     * se registra la fecha de inicio y el cuestionario pasa a "En Proceso".
     */
    @Transactional
    public EstadoCuestionarioResponse iniciar(Integer idCuestionario) {
        Cuestionario c = buscar(idCuestionario);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (c.verificarVencimiento(ahora, configuracion.getDiasMaxActivo())) {
            cuestionarioDao.save(c);
            return respuesta(c, mensajeVencimiento(c));
        }
        Evaluacion evaluacion = c.getEvaluacion();
        List<Pregunta> elegidas = new ArrayList<>();
        evaluacion.getPuesto().getCompetencias().stream()
                .flatMap(competencia -> competencia.getFactoresEvaluables().stream())
                .forEach(factor -> elegidas.addAll(elegirAlAzar(factor.getPreguntasActivas(), Factor.PREGUNTAS_POR_FACTOR)));
        Collections.shuffle(elegidas, random);
        c.iniciar(elegidas, evaluacion.getBloqueTamanio(), ahora);
        cuestionarioDao.save(c);
        return respuesta(c, null);
    }

    /** Paso 4: preguntas del primer bloque sin responder (no se puede volver a bloques anteriores). */
    @Transactional(readOnly = true)
    public BloqueResponse obtenerBloqueActual(Integer idCuestionario) {
        Cuestionario c = buscar(idCuestionario);
        if (c.getEstado() != EstadoCuestionarioFactory.EN_PROCESO) {
            throw new EstadoInvalidoException("El cuestionario no está en proceso");
        }
        int nroBloque = c.getPrimerBloqueSinResponder();
        return BloqueResponse.builder()
                .nroBloque(nroBloque)
                .cantBloques(c.getCantBloques())
                .preguntas(c.getPreguntasBloque(nroBloque).stream().map(BloqueResponse.Pregunta::desde).toList())
                .build();
    }

    /**
     * Pasos 5 a 8: valida que se hayan respondido todas las preguntas del bloque (6.A), guarda el
     * bloque y, si era el último, calcula los resultados y pasa el cuestionario a "Completo".
     * Antes vuelve a verificar el tiempo: si se venció mientras respondía, pasa a "Incompleto".
     */
    @Transactional
    public EstadoCuestionarioResponse responderBloque(Integer idCuestionario, ResponderBloqueRequest request) {
        Cuestionario c = buscar(idCuestionario);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (c.verificarVencimiento(ahora, configuracion.getDiasMaxActivo())) {
            cuestionarioDao.save(c);
            return respuesta(c, mensajeVencimiento(c));
        }
        if (c.getEstado() != EstadoCuestionarioFactory.EN_PROCESO) {
            throw new EstadoInvalidoException("El cuestionario no está en proceso");
        }
        int bloqueActual = c.getPrimerBloqueSinResponder();
        if (request.getNroBloque() == null || request.getNroBloque() != bloqueActual) {
            throw new EstadoInvalidoException("Solo se puede responder el bloque " + bloqueActual + " del cuestionario");
        }
        Map<Integer, Integer> respuestas = Optional.ofNullable(request.getRespuestas()).orElse(List.of()).stream()
                .filter(r -> r.getIdPreguntaCuestionario() != null && r.getIdItem() != null)
                .collect(Collectors.toMap(ResponderBloqueRequest.Respuesta::getIdPreguntaCuestionario,
                        ResponderBloqueRequest.Respuesta::getIdItem, (a, b) -> b));
        List<PreguntaCuestionario> preguntasBloque = c.getPreguntasBloque(bloqueActual);
        List<String> sinResponder = preguntasBloque.stream()
                .filter(p -> !respuestas.containsKey(p.getId()))
                .map(p -> String.valueOf(p.getNroOrden()))
                .toList();
        if (!sinResponder.isEmpty()) {
            throw new ValidacionException("Debe responder todas las preguntas del bloque. Falta responder la(s) pregunta(s): "
                    + String.join(", ", sinResponder));
        }
        Set<Integer> idsBloque = preguntasBloque.stream().map(PreguntaCuestionario::getId).collect(Collectors.toSet());
        if (!idsBloque.containsAll(respuestas.keySet())) {
            throw new ValidacionException("Solo se pueden responder las preguntas del bloque actual");
        }

        c.responder(respuestas);
        String mensaje = null;
        if (c.getPrimerBloqueSinResponder() == 0) {
            c.finalizar(ahora);
            mensaje = MSJ_COMPLETO;
        }
        cuestionarioDao.save(c);
        return respuesta(c, mensaje);
    }

    // ======================= auxiliares =======================

    private List<Pregunta> elegirAlAzar(List<Pregunta> preguntas, int cantidad) {
        List<Pregunta> copia = new ArrayList<>(preguntas);
        Collections.shuffle(copia, random);
        return copia.subList(0, Math.min(cantidad, copia.size()));
    }

    private static String mensajeVencimiento(Cuestionario c) {
        return c.getEstado() == EstadoCuestionarioFactory.SIN_CONTESTAR ? MSJ_SIN_CONTESTAR : MSJ_INCOMPLETO;
    }

    private EstadoCuestionarioResponse respuesta(Cuestionario c, String mensaje) {
        return EstadoCuestionarioResponse.desde(c, configuracion.getInstruccionesCompletas(), mensaje);
    }

    private Cuestionario buscar(Integer idCuestionario) {
        return cuestionarioDao.findById(idCuestionario)
                .orElseThrow(() -> RecursoNoEncontradoException.de("un cuestionario", idCuestionario));
    }
}
