package com.deso.capitalhumano.service;

import com.deso.capitalhumano.Fixtures;
import com.deso.capitalhumano.config.ConfiguracionCuestionario;
import com.deso.capitalhumano.dao.CuestionarioDao;
import com.deso.capitalhumano.domain.*;
import com.deso.capitalhumano.dto.cuestionario.BloqueResponse;
import com.deso.capitalhumano.dto.cuestionario.EstadoCuestionarioResponse;
import com.deso.capitalhumano.dto.cuestionario.ResponderBloqueRequest;
import com.deso.capitalhumano.exception.EstadoInvalidoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuestionarioServiceTest {

    @Mock
    private CuestionarioDao cuestionarioDao;

    private final ConfiguracionCuestionario configuracion = new ConfiguracionCuestionario();
    private CuestionarioService service;
    private Cuestionario cuestionario;
    private Competencia liderazgo;

    @BeforeEach
    void setUp() {
        service = conReloj(Fixtures.RELOJ);
        OpcionDeRespuesta opcion = Fixtures.opcionVerdaderoFalso();
        liderazgo = Fixtures.competenciaEvaluable(1, "LIDERAZGO", opcion);
        Competencia comunicacion = Fixtures.competenciaEvaluable(2, "COMUNICACIÓN", opcion);
        // factor con una sola pregunta: no se evalúa
        Fixtures.pregunta(Fixtures.factor(comunicacion, 99, 2), opcion, 999);
        Puesto puesto = Fixtures.puesto(liderazgo, comunicacion);
        cuestionario = Fixtures.cuestionario(Fixtures.evaluacion(puesto, Fixtures.AHORA.minusDays(1)), Fixtures.candidato(1, "GARCIA", "LUIS"));
        lenient().when(cuestionarioDao.findById(cuestionario.getId())).thenReturn(Optional.of(cuestionario));
    }

    private CuestionarioService conReloj(Clock reloj) {
        return new CuestionarioService(cuestionarioDao, configuracion, reloj);
    }

    private CuestionarioService enMinutos(long minutos) {
        return conReloj(Clock.offset(Fixtures.RELOJ, Duration.ofMinutes(minutos)));
    }

    private void iniciar() {
        service.iniciar(cuestionario.getId());
        Fixtures.numerarPreguntas(cuestionario);
    }

    /** Responde todo el bloque con VERDADERO (10 puntos) o FALSO (0 puntos). */
    private ResponderBloqueRequest responderBloque(int nroBloque, int idItem) {
        List<ResponderBloqueRequest.Respuesta> respuestas = cuestionario.getPreguntasBloque(nroBloque).stream()
                .map(p -> new ResponderBloqueRequest.Respuesta(p.getId(), idItem))
                .toList();
        return new ResponderBloqueRequest(nroBloque, respuestas);
    }

    @Test
    void ingresoRegistraElAccesoYDevuelveLasInstrucciones() {
        EstadoCuestionarioResponse r = service.ingresar(cuestionario.getId());

        assertThat(r.isVigente()).isTrue();
        assertThat(r.getEstado()).isEqualTo("ACTIVO");
        assertThat(r.getInstrucciones()).contains("60 minutos").contains("5");
        assertThat(r.getMensaje()).isNull();
        assertThat(cuestionario.getCantAccesos()).isEqualTo(1);
        assertThat(cuestionario.getFechaUltimoAcceso()).isEqualTo(Fixtures.AHORA);
        verify(cuestionarioDao).save(cuestionario);
    }

    @Test
    void activoPorMasDeLosDiasPermitidosPasaASinContestar() {
        EstadoCuestionarioResponse r = conReloj(Clock.offset(Fixtures.RELOJ, Duration.ofDays(10))).ingresar(cuestionario.getId());

        assertThat(r.getEstado()).isEqualTo("SIN CONTESTAR");
        assertThat(r.isVigente()).isFalse();
        assertThat(r.getMensaje()).isEqualTo(CuestionarioService.MSJ_SIN_CONTESTAR);
    }

    @Test
    void superarLosAccesosMaximosLoDejaIncompleto() {
        cuestionario.setCantAccesos(5);

        EstadoCuestionarioResponse r = service.ingresar(cuestionario.getId());

        assertThat(r.getEstado()).isEqualTo("INCOMPLETO");
        assertThat(r.getMensaje()).isEqualTo(CuestionarioService.MSJ_INCOMPLETO);
    }

    @Test
    void cuestionarioFinalizadoNoPuedeCompletarse() {
        cuestionario.verificarVencimiento(Fixtures.AHORA.plusDays(30), 7);

        EstadoCuestionarioResponse r = service.ingresar(cuestionario.getId());

        assertThat(r.isVigente()).isFalse();
        assertThat(r.getMensaje()).contains("SIN CONTESTAR");
        assertThat(cuestionario.getCantAccesos()).isZero();
    }

    @Test
    void iniciarEligeDosPreguntasPorFactorEvaluableYArmaLosBloques() {
        EstadoCuestionarioResponse r = service.iniciar(cuestionario.getId());

        assertThat(r.getEstado()).isEqualTo("EN PROCESO");
        assertThat(cuestionario.getFechaInicio()).isEqualTo(Fixtures.AHORA);
        assertThat(cuestionario.getPreguntas()).hasSize(4)
                .extracting(pc -> pc.getPregunta().getId()).doesNotContain(999);
        assertThat(cuestionario.getPreguntas()).extracting(PreguntaCuestionario::getNroOrden).containsExactly(1, 2, 3, 4);
        assertThat(cuestionario.getCantBloques()).isEqualTo(2);
        assertThat(r.getBloqueActual()).isEqualTo(1);
    }

    @Test
    void noSePuedeIniciarDosVeces() {
        iniciar();

        assertThatThrownBy(() -> service.iniciar(cuestionario.getId())).isInstanceOf(EstadoInvalidoException.class);
    }

    @Test
    void iniciarUnCuestionarioVencidoNoLoArma() {
        EstadoCuestionarioResponse r = conReloj(Clock.offset(Fixtures.RELOJ, Duration.ofDays(10))).iniciar(cuestionario.getId());

        assertThat(r.getEstado()).isEqualTo("SIN CONTESTAR");
        assertThat(cuestionario.getPreguntas()).isEmpty();
    }

    @Test
    void bloqueActualDevuelveLasPreguntasConSusOpciones() {
        iniciar();

        BloqueResponse b = service.obtenerBloqueActual(cuestionario.getId());

        assertThat(b.getNroBloque()).isEqualTo(1);
        assertThat(b.getCantBloques()).isEqualTo(2);
        assertThat(b.getPreguntas()).hasSize(2)
                .allSatisfy(p -> assertThat(p.getOpciones()).extracting(BloqueResponse.Opcion::getDescripcion)
                        .containsExactly("VERDADERO", "FALSO"));
    }

    @Test
    void bloqueActualSoloSiEstaEnProceso() {
        assertThatThrownBy(() -> service.obtenerBloqueActual(cuestionario.getId())).isInstanceOf(EstadoInvalidoException.class);
    }

    @Test
    void completarTodosLosBloquesCalculaLosResultados() {
        iniciar();

        EstadoCuestionarioResponse r1 = enMinutos(10).responderBloque(cuestionario.getId(), responderBloque(1, 1));
        assertThat(r1.getBloqueActual()).isEqualTo(2);
        assertThat(r1.getMensaje()).isNull();

        EstadoCuestionarioResponse r2 = enMinutos(20).responderBloque(cuestionario.getId(), responderBloque(2, 1));

        assertThat(r2.getEstado()).isEqualTo("COMPLETO");
        assertThat(r2.getMensaje()).isEqualTo(CuestionarioService.MSJ_COMPLETO);
        assertThat(cuestionario.getFechaFin()).isEqualTo(Fixtures.AHORA.plusMinutes(20));
        assertThat(cuestionario.getResultados()).hasSize(2)
                .allSatisfy(rc -> assertThat(rc.getPuntajeObtenido()).isEqualTo(10.0));
        assertThat(cuestionario.getResultado(liderazgo)).get()
                .satisfies(rc -> assertThat(rc.getFactores()).singleElement()
                        .satisfies(rf -> assertThat(rf.getPuntajeObtenido()).isEqualTo(10.0)));
        assertThat(cuestionario.getPuntajeTotal()).contains(10.0);
    }

    @Test
    void debenResponderseTodasLasPreguntasDelBloque() {
        iniciar();
        ResponderBloqueRequest request = responderBloque(1, 1);
        PreguntaCuestionario segunda = cuestionario.getPreguntasBloque(1).get(1);
        request.setRespuestas(request.getRespuestas().subList(0, 1));

        assertThatThrownBy(() -> service.responderBloque(cuestionario.getId(), request))
                .isInstanceOf(ValidacionException.class)
                .hasMessageContaining("Falta responder la(s) pregunta(s): " + segunda.getNroOrden());
    }

    @Test
    void noSePuedeResponderOtroBloque() {
        iniciar();

        assertThatThrownBy(() -> service.responderBloque(cuestionario.getId(), responderBloque(2, 1)))
                .isInstanceOf(EstadoInvalidoException.class)
                .hasMessageContaining("bloque 1");
    }

    @Test
    void noSePuedenResponderPreguntasDeOtroBloque() {
        iniciar();
        ResponderBloqueRequest request = responderBloque(1, 1);
        PreguntaCuestionario deOtroBloque = cuestionario.getPreguntasBloque(2).get(0);
        request.setRespuestas(new java.util.ArrayList<>(request.getRespuestas()));
        request.getRespuestas().add(new ResponderBloqueRequest.Respuesta(deOtroBloque.getId(), 1));

        assertThatThrownBy(() -> service.responderBloque(cuestionario.getId(), request))
                .isInstanceOf(ValidacionException.class)
                .hasMessageContaining("bloque actual");
    }

    @Test
    void responderSinIniciarEsInvalido() {
        assertThatThrownBy(() -> service.responderBloque(cuestionario.getId(), new ResponderBloqueRequest(1, List.of())))
                .isInstanceOf(EstadoInvalidoException.class);
    }

    @Test
    void siSeVencioElTiempoMientrasRespondiaQuedaIncompleto() {
        iniciar();

        EstadoCuestionarioResponse r = enMinutos(61).responderBloque(cuestionario.getId(), responderBloque(1, 1));

        assertThat(r.getEstado()).isEqualTo("INCOMPLETO");
        assertThat(r.getMensaje()).isEqualTo(CuestionarioService.MSJ_INCOMPLETO);
        assertThat(cuestionario.getPreguntasBloque(1)).noneMatch(PreguntaCuestionario::estaRespondida);
    }

    @Test
    void cuestionarioInexistente() {
        when(cuestionarioDao.findById(-1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.ingresar(-1)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
