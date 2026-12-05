package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Puntaje obtenido por el candidato en un factor (suma de ponderaciones / 2). */
@Entity
@Table(name = "resultado_factor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultadoFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultado_fact")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_resultado_comp")
    private ResultadoCompetencia resultadoCompetencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_factor")
    private Factor factor;

    @Column(name = "puntaje_obtenido", nullable = false)
    private Double puntajeObtenido;
}
