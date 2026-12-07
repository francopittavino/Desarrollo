package com.deso.capitalhumano.dto.opcion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
    private String descripcion;

    @Valid
    @NotNull(message = "Debe ingresar al menos 2 opciones")
    @Size(min = 2, message = "Debe ingresar al menos 2 opciones")
    @Builder.Default
    private List<Item> items = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        @NotNull(message = "Cada opción debe tener su orden")
        private Integer orden;

        @NotBlank(message = "Cada opción debe tener su descripción")
        @Size(max = 200, message = "La descripción de cada opción admite hasta 200 caracteres")
        private String descripcion;
    }
}
