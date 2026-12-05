package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Evaluación de un grupo de candidatos para un puesto (CU025). */
@Entity
@Table(name = "evaluacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evaluacion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_puesto")
    private Puesto puesto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_consultor")
    private Consultor consultor;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    /** Cantidad de preguntas por bloque (paso del wizard del CU026). */
    @Column(name = "bloque_tamanio", nullable = false)
    private Integer bloqueTamanio;

    @Builder.Default
    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cuestionario> cuestionarios = new ArrayList<>();

    /**
     * CU025 paso 13: crea un cuestionario en estado "Activo" para el candidato, con la clave de
     * ingreso que se le mostró al consultor. Todos los cuestionarios salen del mismo puesto
     * (mismo modelo de competencias, factores y preguntas).
     */
    public Cuestionario crearCuestionario(Candidato candidato, String clave, int tiempoMax, int accesosMaximos) {
        Cuestionario c = Cuestionario.crearActivo(this, candidato, clave, tiempoMax, accesosMaximos, fechaCreacion);
        cuestionarios.add(c);
        return c;
    }

    public long getCantidadCompletos() {
        return cuestionarios.stream().filter(Cuestionario::estaCompleto).count();
    }
}
