package com.deso.capitalhumano.dto.competencia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU017: código, nombre, descripción, competencia y número de orden del factor. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FactorRequest {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 20, message = "El código admite hasta 20 caracteres")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
    private String descripcion;

    @NotNull(message = "La competencia es obligatoria")
    private Integer idCompetencia;

    @NotNull(message = "El número de orden es obligatorio")
    @Positive(message = "El número de orden debe ser mayor a 0")
    private Integer nroOrden;
}
