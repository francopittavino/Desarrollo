package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Factor de una competencia; agrupa las preguntas que la evalúan. */
@Entity
@Table(name = "factor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Factor {

    /** CU026 obs. (1): se toman al azar 2 preguntas por factor. */
    public static final int PREGUNTAS_POR_FACTOR = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_factor")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(name = "nro_orden", nullable = false)
    private Integer nroOrden;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_baja")
    private LocalDate fechaBaja;

    @Builder.Default
    @OneToMany(mappedBy = "factor", fetch = FetchType.LAZY)
    private List<Pregunta> preguntas = new ArrayList<>();

    public List<Pregunta> getPreguntasActivas() {
        return preguntas.stream().filter(Pregunta::isActivo).toList();
    }

    public boolean tieneSuficientesPreguntas() {
        return getPreguntasActivas().size() >= PREGUNTAS_POR_FACTOR;
    }
}
