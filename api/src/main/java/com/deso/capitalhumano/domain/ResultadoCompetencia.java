package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/** Puntaje obtenido por el candidato en una competencia (CU026 obs. 3). */
@Entity
@Table(name = "resultado_competencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultadoCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultado_comp")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario")
    private Cuestionario cuestionario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(name = "puntaje_obtenido", nullable = false)
    private Double puntajeObtenido;

    @Builder.Default
    @OneToMany(mappedBy = "resultadoCompetencia", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ResultadoFactor> factores = new ArrayList<>();

    public void agregarResultadoFactor(Factor factor, double puntaje) {
        factores.add(ResultadoFactor.builder().resultadoCompetencia(this).factor(factor).puntajeObtenido(puntaje).build());
    }
}
