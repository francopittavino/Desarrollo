package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Opción elegida por el candidato para una pregunta del cuestionario. */
@Entity
@Table(name = "respuesta_candidata")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RespuestaCandidata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_respuesta")
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta_cuest", unique = true)
    private PreguntaCuestionario preguntaCuestionario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item")
    private ItemOpcionDeRespuesta item;

    /** Copia de la ponderación vigente al momento de responder. */
    @Column(nullable = false)
    private Double ponderacion;
}
