package com.deso.capitalhumano.dto.opcion;

import com.deso.capitalhumano.domain.OpcionDeRespuesta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpcionRespuestaResponse {

    private Integer id;
    private String nombre;
    private String descripcion;
    private List<Item> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Integer id;
        private Integer orden;
        private String descripcion;
    }

    public static OpcionRespuestaResponse desde(OpcionDeRespuesta o) {
        return OpcionRespuestaResponse.builder()
                .id(o.getId())
                .nombre(o.getNombre())
                .descripcion(o.getDescripcion())
                .items(o.getItemsActivos().stream()
                        .map(i -> new Item(i.getId(), i.getOrden(), i.getDescripcion()))
                        .toList())
                .build();
    }
}
