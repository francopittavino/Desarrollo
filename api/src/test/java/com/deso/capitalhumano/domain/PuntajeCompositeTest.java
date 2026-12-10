package com.deso.capitalhumano.domain;

import com.deso.capitalhumano.domain.puntaje.ComponentePuntaje;
import com.deso.capitalhumano.domain.puntaje.PuntajeFactor;
import com.deso.capitalhumano.domain.puntaje.PuntajePromedio;
import com.deso.capitalhumano.domain.puntaje.PuntajeSimple;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/** Patrón Composite del cálculo de puntajes (CU026 obs. 3). */
class PuntajeCompositeTest {

    @Test
    void laHojaDevuelveSuValor() {
        assertThat(new PuntajeSimple(7.5).calcularPuntaje()).isEqualTo(7.5);
    }

    @Test
    void elFactorSumaLasPonderacionesYDividePorLasPreguntasPorFactor() {
        ComponentePuntaje factor = new PuntajeFactor(Factor.PREGUNTAS_POR_FACTOR)
                .agregar(new PuntajeSimple(10))
                .agregar(new PuntajeSimple(4));

        assertThat(factor.calcularPuntaje()).isEqualTo(7.0);
    }

    @Test
    void elFactorRechazaUnDivisorInvalido() {
        assertThatThrownBy(() -> new PuntajeFactor(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void elPromedioSinHijosEsCero() {
        assertThat(new PuntajePromedio().calcularPuntaje()).isZero();
    }

    @Test
    void elCuestionarioSeCalculaRecorriendoTodoElArbol() {
        // competencia A: factores (10 + 4) / 2 = 7 y (6 + 6) / 2 = 6 -> promedio 6.5
        ComponentePuntaje competenciaA = new PuntajePromedio()
                .agregar(new PuntajeFactor(2).agregar(new PuntajeSimple(10)).agregar(new PuntajeSimple(4)))
                .agregar(new PuntajeFactor(2).agregar(new PuntajeSimple(6)).agregar(new PuntajeSimple(6)));
        // competencia B: un factor (9 + 0) / 2 = 4.5
        ComponentePuntaje competenciaB = new PuntajePromedio()
                .agregar(new PuntajeFactor(2).agregar(new PuntajeSimple(9)).agregar(new PuntajeSimple(0)));

        // El cliente trata igual a hojas y compuestos: el cuestionario promedia sus competencias
        ComponentePuntaje cuestionario = new PuntajePromedio().agregar(competenciaA).agregar(competenciaB);

        assertThat(competenciaA.calcularPuntaje()).isEqualTo(6.5);
        assertThat(competenciaB.calcularPuntaje()).isEqualTo(4.5);
        assertThat(cuestionario.calcularPuntaje()).isCloseTo(5.5, within(1e-9));
    }

    @Test
    void losHijosNoSePuedenModificarDesdeAfuera() {
        PuntajePromedio compuesto = new PuntajePromedio();
        compuesto.agregar(new PuntajeSimple(1));

        assertThat(compuesto.getHijos()).hasSize(1);
        assertThatThrownBy(() -> compuesto.getHijos().add(new PuntajeSimple(2)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
