package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Cada una de las opciones que se muestran al candidato (ej.: VERDADERO). */
@Entity
@Table(name = "item_opcion_de_respuesta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemOpcionDeRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_opcion")
    private OpcionDeRespuesta opcion;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;
}
