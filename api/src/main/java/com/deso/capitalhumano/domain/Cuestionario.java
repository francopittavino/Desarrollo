package com.deso.capitalhumano.domain;

import com.deso.capitalhumano.domain.estado.EstadoCuestionario;
import com.deso.capitalhumano.domain.estado.EstadoCuestionarioConverter;
import com.deso.capitalhumano.domain.estado.EstadoCuestionarioFactory;
import com.deso.capitalhumano.domain.puntaje.ComponentePuntaje;
import com.deso.capitalhumano.domain.puntaje.PuntajeFactor;
import com.deso.capitalhumano.domain.puntaje.PuntajePromedio;
import com.deso.capitalhumano.domain.puntaje.PuntajeSimple;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Cuestionario que completa un candidato (CU026). Es el <b>contexto</b> del patrón State:
 * delega en {@link EstadoCuestionario} las operaciones que dependen del estado.
 */
@Entity
@Table(name = "cuestionario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuestionario")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evaluacion")
    private Evaluacion evaluacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_candidato")
    private Candidato candidato;

    @Column(nullable = false, length = 8)
    private String clave;

    @Convert(converter = EstadoCuestionarioConverter.class)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCuestionario estado;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "fecha_cambio_estado", nullable = false)
    private LocalDateTime fechaCambioEstado;

    @Column(name = "fecha_ultimo_acceso")
    private LocalDateTime fechaUltimoAcceso;

    @Builder.Default
    @Column(name = "cant_accesos", nullable = false)
    private int cantAccesos = 0;

    @Column(name = "accesos_maximos", nullable = false)
    private int accesosMaximos;

    /** Minutos que tiene el candidato para completarlo desde el primer ingreso (CU026 obs. 2). */
    @Column(name = "tiempo_max", nullable = false)
    private int tiempoMax;

    @Builder.Default
    @OneToMany(mappedBy = "cuestionario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("nroOrden ASC")
    private List<PreguntaCuestionario> preguntas = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "cuestionario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ResultadoCompetencia> resultados = new ArrayList<>();

    /** CU025 paso 13: los cuestionarios se crean en estado "Activo". */
    static Cuestionario crearActivo(Evaluacion evaluacion, Candidato candidato, String clave,
                                    int tiempoMax, int accesosMaximos, LocalDateTime fecha) {
        return Cuestionario.builder()
                .evaluacion(evaluacion)
                .candidato(candidato)
                .clave(clave)
                .tiempoMax(tiempoMax)
                .accesosMaximos(accesosMaximos)
                .estado(EstadoCuestionarioFactory.ACTIVO)
                .fechaCambioEstado(fecha)
                .build();
    }

    // ---------------- Patrón State: el comportamiento depende del estado actual ----------------

    /** Lo usan los estados concretos para hacer la transición. */
    public void cambiarEstado(EstadoCuestionario nuevo, LocalDateTime fecha) {
        this.estado = nuevo;
        this.fechaCambioEstado = fecha;
    }

    /** CU026 paso 1: cada ingreso del candidato suma un acceso. */
    public void registrarAcceso(LocalDateTime ahora) {
        cantAccesos++;
        fechaUltimoAcceso = ahora;
    }

    public boolean verificarVencimiento(LocalDateTime ahora, int diasMaxActivo) {
        return estado.verificarVencimiento(this, ahora, diasMaxActivo);
    }

    public boolean superoAccesosMaximos() {
        return cantAccesos > accesosMaximos;
    }

    /**
     * CU026 paso 3: asocia las preguntas (ya elegidas al azar y mezcladas), las agrupa en bloques
     * del tamaño indicado y pasa a "En Proceso".
     */
    public void iniciar(List<Pregunta> preguntasMezcladas, int preguntasPorBloque, LocalDateTime ahora) {
        estado.iniciar(this, ahora);
        for (int i = 0; i < preguntasMezcladas.size(); i++) {
            preguntas.add(PreguntaCuestionario.builder()
                    .cuestionario(this)
                    .pregunta(preguntasMezcladas.get(i))
                    .nroOrden(i + 1)
                    .nroBloque(i / preguntasPorBloque + 1)
                    .build());
        }
    }

    /** CU026 paso 7: guarda las respuestas de un bloque (idPreguntaCuestionario -> idItemOpcion). */
    public void responder(Map<Integer, Integer> respuestas) {
        estado.responder(this);
        respuestas.forEach((idPreguntaCuest, idItem) -> getPreguntaCuestionario(idPreguntaCuest)
                .orElseThrow(() -> new IllegalArgumentException("La pregunta " + idPreguntaCuest + " no pertenece al cuestionario"))
                .responder(idItem));
    }

    /** CU026 paso 8: calcula los resultados y pasa a "Completo". */
    public void finalizar(LocalDateTime ahora) {
        estado.finalizar(this, ahora);
        calcularResultados();
    }

    public boolean estaVigente() {
        return estado.esVigente();
    }

    public boolean estaCompleto() {
        return estado == EstadoCuestionarioFactory.COMPLETO;
    }

    public boolean estaActivo() {
        return estado == EstadoCuestionarioFactory.ACTIVO;
    }

    public String getNombreEstado() {
        return estado.getNombre();
    }

    // ---------------- Bloques ----------------

    public List<PreguntaCuestionario> getPreguntasBloque(int nroBloque) {
        return preguntas.stream()
                .filter(p -> p.getNroBloque() == nroBloque)
                .sorted(Comparator.comparing(PreguntaCuestionario::getNroOrden))
                .toList();
    }

    public int getCantBloques() {
        return preguntas.stream().mapToInt(PreguntaCuestionario::getNroBloque).max().orElse(0);
    }

    /** CU026 1.C: primer bloque que todavía tiene preguntas sin responder (0 si no queda ninguno). */
    public int getPrimerBloqueSinResponder() {
        return preguntas.stream()
                .filter(p -> !p.estaRespondida())
                .mapToInt(PreguntaCuestionario::getNroBloque)
                .min()
                .orElse(0);
    }

    public Optional<PreguntaCuestionario> getPreguntaCuestionario(Integer idPreguntaCuest) {
        return preguntas.stream().filter(p -> Objects.equals(p.getId(), idPreguntaCuest)).findFirst();
    }

    // ---------------- Resultados (CU026 obs. 3) ----------------

    /**
     * Algoritmo del CU026 obs. (3), resuelto con el patrón Composite ({@link ComponentePuntaje}):
     * <pre>
     * Por cada competencia {
     *   Por cada factor: total factor = suma de las ponderaciones elegidas / 2
     *   total competencia = suma de los totales de los factores / cantidad de factores evaluados
     * }
     * </pre>
     * Arma el árbol competencia ({@link PuntajePromedio}) → factor ({@link PuntajeFactor}) → respuesta
     * ({@link PuntajeSimple}) y guarda el puntaje de cada nodo en los resultados.
     */
    void calcularResultados() {
        resultados.clear();
        Map<Competencia, Map<Factor, PuntajeFactor>> arbol = new LinkedHashMap<>();
        preguntas.stream()
                .filter(PreguntaCuestionario::estaRespondida)
                .forEach(pc -> {
                    Factor factor = pc.getPregunta().getFactor();
                    arbol.computeIfAbsent(factor.getCompetencia(), k -> new LinkedHashMap<>())
                            .computeIfAbsent(factor, k -> new PuntajeFactor(Factor.PREGUNTAS_POR_FACTOR))
                            .agregar(new PuntajeSimple(pc.getRespuesta().getPonderacion()));
                });
        arbol.forEach((competencia, factores) -> {
            ResultadoCompetencia rc = ResultadoCompetencia.builder().cuestionario(this).competencia(competencia).build();
            PuntajePromedio puntajeCompetencia = new PuntajePromedio();
            factores.forEach((factor, puntajeFactor) -> {
                puntajeCompetencia.agregar(puntajeFactor);
                rc.agregarResultadoFactor(factor, redondear(puntajeFactor.calcularPuntaje()));
            });
            rc.setPuntajeObtenido(redondear(puntajeCompetencia.calcularPuntaje()));
            resultados.add(rc);
        });
    }

    public Optional<ResultadoCompetencia> getResultado(Competencia competencia) {
        return resultados.stream()
                .filter(r -> Objects.equals(r.getCompetencia().getId(), competencia.getId()))
                .findFirst();
    }

    /** Puntaje total (atributo derivado del DER): promedio de los puntajes de las competencias (Composite). */
    public Optional<Double> getPuntajeTotal() {
        if (resultados.isEmpty()) {
            return Optional.empty();
        }
        PuntajePromedio total = new PuntajePromedio();
        resultados.forEach(r -> total.agregar(new PuntajeSimple(r.getPuntajeObtenido())));
        return Optional.of(redondear(total.calcularPuntaje()));
    }

    /** CU028: alcanzó la ponderación mínima en todas las competencias del puesto. */
    public boolean alcanzaPonderacionesMinimas(List<CaracteristicaPuesto> caracteristicas) {
        return caracteristicas.stream().allMatch(cp -> getResultado(cp.getCompetencia())
                .map(r -> r.getPuntajeObtenido() >= cp.getPonderacionMinima())
                .orElse(false));
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }
}
