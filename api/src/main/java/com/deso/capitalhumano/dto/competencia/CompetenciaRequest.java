package com.deso.capitalhumano.dto.competencia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CU013: código, nombre, descripción y tipo (TECNICA / ACTITUDINAL) de la competencia. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetenciaRequest {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 20, message = "El código admite hasta 20 caracteres")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
    private String descripcion;

    @NotBlank(message = "El tipo es obligatorio")
    private String tipo;
}
