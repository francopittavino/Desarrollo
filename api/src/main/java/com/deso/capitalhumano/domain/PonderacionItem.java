package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Relación N:M Pregunta-ItemOpcionDeRespuesta con el valor (ponderación) de cada ítem. */
@Entity
@Table(name = "ponderacion_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PonderacionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ponderacion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta")
    private Pregunta pregunta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item")
    private ItemOpcionDeRespuesta item;

    @Column(nullable = false)
    private Double valor;
}
