package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Opción de respuesta reutilizable (ej.: VERDADERO / FALSO) con sus ítems ordenados. */
@Entity
@Table(name = "opcion_de_respuesta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpcionDeRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opcion")
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Builder.Default
    @OneToMany(mappedBy = "opcion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<ItemOpcionDeRespuesta> items = new ArrayList<>();

    public void agregarItem(int orden, String descripcion) {
        items.add(ItemOpcionDeRespuesta.builder().opcion(this).orden(orden).descripcion(descripcion).build());
    }

    /** Ítems activos ordenados por orden de visualización. */
    public List<ItemOpcionDeRespuesta> getItemsActivos() {
        return items.stream()
                .filter(ItemOpcionDeRespuesta::isActivo)
                .sorted(Comparator.comparing(ItemOpcionDeRespuesta::getOrden))
                .toList();
    }
}
