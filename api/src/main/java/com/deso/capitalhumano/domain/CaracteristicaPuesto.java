package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Relación N:M Puesto-Competencia con la ponderación mínima requerida (0 a 10). */
@Entity
@Table(name = "caracteristica_puesto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaracteristicaPuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_caracteristica")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_puesto")
    private Puesto puesto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(name = "ponderacion_minima", nullable = false)
    private Double ponderacionMinima;
}
