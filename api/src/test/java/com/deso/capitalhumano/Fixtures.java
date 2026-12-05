package com.deso.capitalhumano;

import com.deso.capitalhumano.domain.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Objetos de dominio armados en memoria para las pruebas unitarias (sin base de datos). */
public final class Fixtures {

    public static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);
    public static final Clock RELOJ = Clock.fixed(AHORA.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());

    private static final AtomicInteger IDS = new AtomicInteger(100);

    private Fixtures() {
    }

    public static int nuevoId() {
        return IDS.incrementAndGet();
    }

    /** Opción VERDADERO (ítem 1) / FALSO (ítem 2). */
    public static OpcionDeRespuesta opcionVerdaderoFalso() {
        OpcionDeRespuesta o = OpcionDeRespuesta.builder().id(1).nombre("VERDADERO / FALSO").build();
        o.getItems().add(ItemOpcionDeRespuesta.builder().id(1).opcion(o).orden(1).descripcion("VERDADERO").build());
        o.getItems().add(ItemOpcionDeRespuesta.builder().id(2).opcion(o).orden(2).descripcion("FALSO").build());
        return o;
    }

    public static Empresa empresa() {
        return Empresa.builder().id(1).nombre("LOOPCORTEX").build();
    }

    public static Competencia competencia(int id, String nombre) {
        return Competencia.builder().id(id).codigo("C" + id).nombre(nombre).tipo(TipoCompetencia.TECNICA).build();
    }

    public static Factor factor(Competencia competencia, int id, int nroOrden) {
        Factor f = Factor.builder().id(id).competencia(competencia).codigo("F" + id).nombre("FACTOR " + id).nroOrden(nroOrden).build();
        competencia.getFactores().add(f);
        return f;
    }

    /** Pregunta V/F: VERDADERO vale 10 y FALSO 0. */
    public static Pregunta pregunta(Factor factor, OpcionDeRespuesta opcion, int id) {
        Pregunta p = Pregunta.builder().id(id).factor(factor).opcionDeRespuesta(opcion)
                .nombre("PREGUNTA " + id).enunciado("ENUNCIADO " + id).build();
        p.asignarPonderaciones(Map.of(1, 10.0, 2, 0.0));
        factor.getPreguntas().add(p);
        return p;
    }

    /** Competencia con un factor con 2 preguntas V/F (evaluable). */
    public static Competencia competenciaEvaluable(int id, String nombre, OpcionDeRespuesta opcion) {
        Competencia c = competencia(id, nombre);
        Factor f = factor(c, id * 10, 1);
        pregunta(f, opcion, id * 100 + 1);
        pregunta(f, opcion, id * 100 + 2);
        return c;
    }

    public static Puesto puesto(Competencia... competencias) {
        Puesto p = Puesto.builder().id(1).empresa(empresa()).codigo("082").nombre("ENCARGADO").descripcion("DESC").build();
        for (Competencia c : competencias) {
            p.agregarCaracteristica(c, 5.0);
        }
        return p;
    }

    public static Candidato candidato(int id, String apellido, String nombre) {
        return Candidato.builder().id(id).nroCandidato(String.format("%05d", id)).apellido(apellido).nombre(nombre)
                .tipoDoc(TipoDocumento.DNI).nroDoc("3000000" + id).fechaNacimiento(LocalDate.of(1990, 1, 1)).build();
    }

    public static Consultor consultor() {
        return Consultor.builder().id(1).usuario("JPEREZ").nombre("JUAN").apellido("PEREZ").empresa(empresa()).build();
    }

    public static Evaluacion evaluacion(Puesto puesto, LocalDateTime fechaCreacion) {
        return Evaluacion.builder().id(1).puesto(puesto).consultor(consultor()).fechaCreacion(fechaCreacion).bloqueTamanio(2).build();
    }

    /** Cuestionario ACTIVO del candidato, creado en la fecha de la evaluación. */
    public static Cuestionario cuestionario(Evaluacion evaluacion, Candidato candidato) {
        Cuestionario c = evaluacion.crearCuestionario(candidato, "ABCD2345", 60, 5);
        c.setId(nuevoId());
        candidato.getCuestionarios().add(c);
        return c;
    }

    /** Pone ids a las preguntas del cuestionario (en la base los asigna el IDENTITY). */
    public static void numerarPreguntas(Cuestionario c) {
        c.getPreguntas().forEach(pc -> pc.setId(nuevoId()));
    }
}
