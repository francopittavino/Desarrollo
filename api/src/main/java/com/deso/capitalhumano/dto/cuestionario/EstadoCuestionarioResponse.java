package com.deso.capitalhumano.dto.cuestionario;

import com.deso.capitalhumano.domain.Cuestionario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CU026: situación del cuestionario del candidato. Si "vigente" es false el candidato ya no
 * puede continuar y "mensaje" explica por qué (1.A, 1.B o cuestionario completado).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoCuestionarioResponse {

    private Integer idCuestionario;
    private String estado;
    private boolean vigente;
    private String candidato;
    private String puesto;
    private String empresa;
    private String instrucciones;
    private int cantBloques;
    /** Primer bloque sin responder (0 si no queda ninguno). */
    private int bloqueActual;
    private String mensaje;

    public static EstadoCuestionarioResponse desde(Cuestionario c, String instrucciones, String mensaje) {
        return EstadoCuestionarioResponse.builder()
                .idCuestionario(c.getId())
                .estado(c.getNombreEstado())
                .vigente(c.estaVigente())
                .candidato(c.getCandidato().getNombre() + " " + c.getCandidato().getApellido())
                .puesto(c.getEvaluacion().getPuesto().getNombre())
                .empresa(c.getEvaluacion().getPuesto().getEmpresa().getNombre())
                .instrucciones(instrucciones)
                .cantBloques(c.getCantBloques())
                .bloqueActual(c.getPrimerBloqueSinResponder())
                .mensaje(mensaje)
                .build();
    }
}
