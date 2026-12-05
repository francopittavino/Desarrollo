package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Pregunta asignada a un cuestionario, con su posición y su bloque (paso del wizard). */
@Entity
@Table(name = "pregunta_cuestionario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaCuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pregunta_cuest")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario")
    private Cuestionario cuestionario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta")
    private Pregunta pregunta;

    @Column(name = "nro_orden", nullable = false)
    private Integer nroOrden;

    @Column(name = "nro_bloque", nullable = false)
    private Integer nroBloque;

    @OneToOne(mappedBy = "preguntaCuestionario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private RespuestaCandidata respuesta;

    public boolean estaRespondida() {
        return respuesta != null;
    }

    /** Registra la opción elegida con la ponderación que la pregunta le asigna a ese ítem. */
    void responder(Integer idItem) {
        if (estaRespondida()) {
            throw new IllegalArgumentException("La pregunta " + nroOrden + " ya fue respondida");
        }
        ItemOpcionDeRespuesta item = pregunta.getOpcionDeRespuesta().getItemsActivos().stream()
                .filter(i -> i.getId().equals(idItem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Opción inválida para la pregunta " + nroOrden));
        this.respuesta = RespuestaCandidata.builder()
                .preguntaCuestionario(this)
                .item(item)
                .ponderacion(pregunta.getValorPonderacion(idItem))
                .build();
    }
}
