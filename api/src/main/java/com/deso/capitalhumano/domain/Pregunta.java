package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Pregunta de un factor, con la ponderación que asigna a cada ítem de su opción de respuesta. */
@Entity
@Table(name = "pregunta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pregunta")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_factor")
    private Factor factor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_opcion")
    private OpcionDeRespuesta opcionDeRespuesta;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(nullable = false, length = 500)
    private String enunciado;

    @Column(length = 300)
    private String descripcion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_baja")
    private LocalDate fechaBaja;

    @Builder.Default
    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PonderacionItem> ponderaciones = new ArrayList<>();

    /**
     * Reemplaza las ponderaciones por las indicadas (idItem -> valor) para los ítems activos
     * de la opción de respuesta actual.
     */
    public void asignarPonderaciones(Map<Integer, Double> valoresPorItem) {
        List<ItemOpcionDeRespuesta> items = opcionDeRespuesta.getItemsActivos();
        List<Integer> idsItems = items.stream().map(ItemOpcionDeRespuesta::getId).toList();
        // Se actualizan en el lugar las que ya existen (evita violar UNIQUE(id_pregunta, id_item) al modificar)
        ponderaciones.removeIf(p -> !idsItems.contains(p.getItem().getId()));
        for (ItemOpcionDeRespuesta item : items) {
            Double valor = valoresPorItem.get(item.getId());
            ponderaciones.stream()
                    .filter(p -> Objects.equals(p.getItem().getId(), item.getId()))
                    .findFirst()
                    .ifPresentOrElse(
                            p -> p.setValor(valor),
                            () -> ponderaciones.add(PonderacionItem.builder()
                                    .pregunta(this).item(item).valor(valor).build()));
        }
    }

    /** Valor que esta pregunta asigna al ítem elegido por el candidato (0 si no tiene). */
    public double getValorPonderacion(Integer idItem) {
        return ponderaciones.stream()
                .filter(p -> Objects.equals(p.getItem().getId(), idItem))
                .mapToDouble(PonderacionItem::getValor)
                .findFirst()
                .orElse(0);
    }

    /** CU023: baja lógica. */
    public void darDeBaja() {
        this.activo = false;
        this.fechaBaja = LocalDate.now();
    }
}
