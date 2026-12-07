package com.deso.capitalhumano.dto.puesto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * CU009: código, nombre, descripción, empresa y características del puesto
 * (competencias con la ponderación deseada en cada una).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuestoRequest {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 20, message = "El código admite hasta 20 caracteres")
    private String codigo;

    @NotBlank(message = "El nombre del puesto es obligatorio")
    @Size(max = 100, message = "El nombre del puesto admite hasta 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
    private String descripcion;

    @NotNull(message = "La empresa es obligatoria")
    private Integer idEmpresa;

    @Valid
    @NotEmpty(message = "El puesto debe tener al menos una competencia")
    @Builder.Default
    private List<Caracteristica> caracteristicas = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Caracteristica {
        @NotNull(message = "Cada característica debe indicar la competencia")
        private Integer idCompetencia;

        @NotNull(message = "Cada competencia debe tener su ponderación")
        private Double ponderacion;
    }
}
