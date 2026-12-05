package com.deso.capitalhumano.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Repositorio de configuraciones del sistema (CU026: "Las instrucciones del cuestionario y los
 * parámetros se toman de un repositorio de configuraciones del sistema").
 * Los valores se leen de application.properties (prefijo app.cuestionario).
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.cuestionario")
public class ConfiguracionCuestionario {

    /** Cantidad de preguntas por bloque (paso del wizard). */
    private int preguntasPorBloque = 4;

    /** Minutos que tiene el candidato para completar el cuestionario desde el primer ingreso. */
    private int tiempoMaxMinutos = 60;

    /** Cantidad máxima de ingresos permitidos. */
    private int accesosMaximos = 5;

    /** Días que el cuestionario puede estar "Activo" sin que el candidato lo comience. */
    private int diasMaxActivo = 7;

    private String instrucciones = """
            El cuestionario está dividido en bloques de preguntas. En cada bloque tiene que responder \
            TODAS las preguntas eligiendo una opción y presionar "Siguiente" (o "Finalizar" en el último \
            bloque). Una vez guardado un bloque no se puede volver a verlo ni modificarlo. Si sale, puede \
            volver a ingresar con su documento y clave y continuar desde el primer bloque sin responder, \
            siempre que no se supere el tiempo máximo ({tiempo} minutos desde el primer ingreso) ni la \
            cantidad máxima de accesos ({accesos}).""";

    /** Instrucciones con los parámetros reemplazados. */
    public String getInstruccionesCompletas() {
        return instrucciones
                .replace("{tiempo}", String.valueOf(tiempoMaxMinutos))
                .replace("{accesos}", String.valueOf(accesosMaximos));
    }
}
