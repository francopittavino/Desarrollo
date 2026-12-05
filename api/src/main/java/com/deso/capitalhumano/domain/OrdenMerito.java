package com.deso.capitalhumano.domain;

import com.deso.capitalhumano.domain.estado.EstadoActivo;
import com.deso.capitalhumano.domain.estado.EstadoEnProceso;
import com.deso.capitalhumano.domain.estado.EstadoIncompleto;
import com.deso.capitalhumano.domain.estado.EstadoSinContestar;
import lombok.Getter;

import java.util.*;

/**
 * CU028: orden de mérito de un puesto (no se persiste, se calcula a partir de los cuestionarios).
 * <ul>
 *   <li>Alcanzaron: cuestionarios completos que alcanzaron las ponderaciones mínimas de todas las
 *       competencias del puesto, ordenados por puntaje obtenido.</li>
 *   <li>No alcanzaron: completos que no las alcanzaron (también se muestran).</li>
 *   <li>El resto, agrupado por estado del cuestionario.</li>
 * </ul>
 */
@Getter
public class OrdenMerito {

    private static final List<String> ORDEN_ESTADOS = List.of(
            EstadoEnProceso.NOMBRE, EstadoActivo.NOMBRE, EstadoIncompleto.NOMBRE, EstadoSinContestar.NOMBRE);

    private static final Comparator<Cuestionario> POR_CANDIDATO = Comparator
            .comparing((Cuestionario c) -> c.getCandidato().getApellido())
            .thenComparing(c -> c.getCandidato().getNombre());

    private static final Comparator<Cuestionario> POR_PUNTAJE = Comparator
            .comparing((Cuestionario c) -> c.getPuntajeTotal().orElse(0.0), Comparator.reverseOrder())
            .thenComparing(POR_CANDIDATO);

    private final Puesto puesto;
    private final List<Cuestionario> alcanzaron;
    private final List<Cuestionario> noAlcanzaron;
    private final Map<String, List<Cuestionario>> porEstado;

    public OrdenMerito(Puesto puesto, List<Evaluacion> evaluaciones) {
        this.puesto = puesto;
        List<Cuestionario> cuestionarios = evaluaciones.stream().flatMap(e -> e.getCuestionarios().stream()).toList();
        List<CaracteristicaPuesto> caracteristicas = puesto.getCaracteristicas();
        this.alcanzaron = cuestionarios.stream()
                .filter(c -> c.estaCompleto() && c.alcanzaPonderacionesMinimas(caracteristicas))
                .sorted(POR_PUNTAJE)
                .toList();
        this.noAlcanzaron = cuestionarios.stream()
                .filter(c -> c.estaCompleto() && !c.alcanzaPonderacionesMinimas(caracteristicas))
                .sorted(POR_PUNTAJE)
                .toList();
        Map<String, List<Cuestionario>> grupos = new LinkedHashMap<>();
        ORDEN_ESTADOS.forEach(estado -> {
            List<Cuestionario> grupo = cuestionarios.stream()
                    .filter(c -> c.getNombreEstado().equals(estado))
                    .sorted(POR_CANDIDATO)
                    .toList();
            if (!grupo.isEmpty()) {
                grupos.put(estado, grupo);
            }
        });
        this.porEstado = Collections.unmodifiableMap(grupos);
    }
}
