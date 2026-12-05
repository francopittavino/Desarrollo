package com.deso.capitalhumano.domain;

import com.deso.capitalhumano.Fixtures;
import com.deso.capitalhumano.domain.estado.EstadoCuestionarioFactory;
import com.deso.capitalhumano.exception.EstadoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Patrón State + Factory del cuestionario. */
class EstadoCuestionarioTest {

    private Cuestionario nuevo() {
        Puesto puesto = Fixtures.puesto(Fixtures.competenciaEvaluable(1, "LIDERAZGO", Fixtures.opcionVerdaderoFalso()));
        return Fixtures.cuestionario(Fixtures.evaluacion(puesto, Fixtures.AHORA), Fixtures.candidato(1, "GARCIA", "LUIS"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACTIVO", "EN PROCESO", "COMPLETO", "INCOMPLETO", "SIN CONTESTAR"})
    void laFactoryCreaCadaEstadoPorSuNombre(String nombre) {
        assertThat(EstadoCuestionarioFactory.crear(nombre).getNombre()).isEqualTo(nombre);
    }

    @Test
    void laFactoryRechazaEstadosDesconocidos() {
        assertThatThrownBy(() -> EstadoCuestionarioFactory.crear("OTRO")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void activoNoPuedeResponderNiFinalizar() {
        Cuestionario c = nuevo();

        assertThatThrownBy(() -> c.responder(java.util.Map.of())).isInstanceOf(EstadoInvalidoException.class);
        assertThatThrownBy(() -> c.finalizar(Fixtures.AHORA)).isInstanceOf(EstadoInvalidoException.class);
        assertThat(c.estaActivo()).isTrue();
    }

    @Test
    void losEstadosFinalesNoAdmitenOperaciones() {
        Cuestionario c = nuevo();
        c.verificarVencimiento(Fixtures.AHORA.plusDays(8), 7);

        assertThat(c.getNombreEstado()).isEqualTo("SIN CONTESTAR");
        assertThat(c.estaVigente()).isFalse();
        assertThatThrownBy(() -> c.iniciar(List.of(), 4, Fixtures.AHORA)).isInstanceOf(EstadoInvalidoException.class);
        assertThatThrownBy(() -> c.responder(java.util.Map.of())).isInstanceOf(EstadoInvalidoException.class);
        assertThatThrownBy(() -> c.finalizar(Fixtures.AHORA)).isInstanceOf(EstadoInvalidoException.class);
        assertThat(c.verificarVencimiento(Fixtures.AHORA.plusDays(30), 7)).isFalse();
    }

    @Test
    void enProcesoDentroDelTiempoSigueVigente() {
        Cuestionario c = nuevo();
        c.iniciar(List.of(), 4, Fixtures.AHORA);

        assertThat(c.verificarVencimiento(Fixtures.AHORA.plusMinutes(59), 7)).isFalse();
        assertThat(c.getNombreEstado()).isEqualTo("EN PROCESO");
    }
}
