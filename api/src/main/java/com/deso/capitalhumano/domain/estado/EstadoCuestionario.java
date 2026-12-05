package com.deso.capitalhumano.domain.estado;

import com.deso.capitalhumano.domain.Cuestionario;

import java.time.LocalDateTime;

/**
 * Patrón State: ciclo de vida del cuestionario
 * (Activo -> En Proceso -> Completo | Incompleto, Activo -> Sin Contestar).
 * <p>
 * El {@link Cuestionario} (contexto) delega en su estado actual las operaciones cuyo
 * comportamiento depende del estado; cada estado concreto decide si la operación es válida
 * y a qué estado se pasa.
 */
public interface EstadoCuestionario {

    /** Nombre persistido en la columna cuestionario.estado. */
    String getNombre();

    /** CU026 paso 3: el candidato aceptó las instrucciones y comienza a responder. */
    void iniciar(Cuestionario cuestionario, LocalDateTime ahora);

    /** CU026 paso 7: valida que se pueda guardar un bloque de respuestas. */
    void responder(Cuestionario cuestionario);

    /** CU026 paso 8: se respondió el último bloque. */
    void finalizar(Cuestionario cuestionario, LocalDateTime ahora);

    /**
     * CU026 1.A / 1.B y precondición de accesos: si se venció algún plazo cambia el estado
     * del cuestionario y devuelve {@code true}.
     */
    boolean verificarVencimiento(Cuestionario cuestionario, LocalDateTime ahora, int diasMaxActivo);

    /** Activo o En Proceso: el candidato todavía puede ingresar a completarlo. */
    boolean esVigente();
}
