package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/** Competencia técnica o actitudinal que se evalúa; está compuesta por factores. */
@Entity
@Table(name = "competencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_competencia")
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoCompetencia tipo;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Builder.Default
    @OneToMany(mappedBy = "competencia", fetch = FetchType.LAZY)
    @OrderBy("nroOrden ASC")
    private List<Factor> factores = new ArrayList<>();

    public List<Factor> getFactoresActivos() {
        return factores.stream().filter(Factor::isActivo).toList();
    }

    /** Factores que tienen al menos 2 preguntas activas (los únicos que se pueden evaluar). */
    public List<Factor> getFactoresEvaluables() {
        return getFactoresActivos().stream().filter(Factor::tieneSuficientesPreguntas).toList();
    }

    /**
     * CU025 9.A / CU026 obs. (1): una competencia se puede evaluar si posee al menos
     * un factor con 2 o más preguntas.
     */
    public boolean puedeEvaluarse() {
        return !getFactoresEvaluables().isEmpty();
    }
}
