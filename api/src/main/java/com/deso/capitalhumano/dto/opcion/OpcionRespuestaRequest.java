package com.deso.capitalhumano.dto.opcion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** CU029: nombre, descripción y lista de opciones (orden de visualización, descripción). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpcionRespuestaRequest {

    private String nombre;
    private String descripcion;

    @Builder.Default
    private List<Item> items = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Integer orden;
        private String descripcion;
    }
}
