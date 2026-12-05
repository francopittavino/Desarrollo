package com.deso.capitalhumano.service;

import com.deso.capitalhumano.Fixtures;
import com.deso.capitalhumano.dao.FactorDao;
import com.deso.capitalhumano.dao.OpcionRespuestaDao;
import com.deso.capitalhumano.dao.PreguntaDao;
import com.deso.capitalhumano.domain.Competencia;
import com.deso.capitalhumano.domain.Factor;
import com.deso.capitalhumano.domain.OpcionDeRespuesta;
import com.deso.capitalhumano.domain.Pregunta;
import com.deso.capitalhumano.dto.pregunta.PreguntaRequest;
import com.deso.capitalhumano.dto.pregunta.PreguntaResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import com.deso.capitalhumano.service.auditoria.EventoBaja;
import com.deso.capitalhumano.service.auditoria.PublicadorBajas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreguntaServiceTest {

    @Mock
    private PreguntaDao preguntaDao;
    @Mock
    private FactorDao factorDao;
    @Mock
    private OpcionRespuestaDao opcionRespuestaDao;
    @Mock
    private PublicadorBajas publicadorBajas;

    private PreguntaService service;
    private OpcionDeRespuesta opcion;
    private Competencia competencia;
    private Factor factor;

    @BeforeEach
    void setUp() {
        service = new PreguntaService(preguntaDao, factorDao, opcionRespuestaDao, publicadorBajas, Fixtures.RELOJ);
        opcion = Fixtures.opcionVerdaderoFalso();
        competencia = Fixtures.competencia(1, "LIDERAZGO");
        factor = Fixtures.factor(competencia, 10, 1);
    }

    private PreguntaRequest requestValido() {
        return PreguntaRequest.builder()
                .idCompetencia(1).idFactor(10)
                .nombre("  nueva pregunta ").enunciado("¿es verdad?").descripcion("")
                .idOpcionRespuesta(1)
                .ponderaciones(new ArrayList<>(List.of(new PreguntaRequest.Ponderacion(1, 10.0), new PreguntaRequest.Ponderacion(2, 0.0))))
                .build();
    }

    private void conFactorYOpcion() {
        when(factorDao.findById(10)).thenReturn(Optional.of(factor));
        when(opcionRespuestaDao.findById(1)).thenReturn(Optional.of(opcion));
    }

    @Nested
    class Buscar {
        @Test
        void sinCriteriosInformaError() {
            assertThatThrownBy(() -> service.buscar(null, null, "  "))
                    .isInstanceOf(ValidacionException.class)
                    .hasMessageContaining("al menos uno");
        }

        @Test
        void buscaConElNombreEnMayusculas() {
            Pregunta p = Fixtures.pregunta(factor, opcion, 5);
            when(preguntaDao.buscarPorCriterios(1, null, "LIDER")).thenReturn(List.of(p));

            assertThat(service.buscar(1, null, " lider ")).singleElement()
                    .satisfies(r -> assertThat(r.getNombre()).isEqualTo("PREGUNTA 5"));
        }
    }

    @Nested
    class Obtener {
        @Test
        void devuelveLaPreguntaConSusPonderaciones() {
            Pregunta p = Fixtures.pregunta(factor, opcion, 5);
            when(preguntaDao.findById(5)).thenReturn(Optional.of(p));

            PreguntaResponse r = service.obtener(5);

            assertThat(r.getPonderaciones()).hasSize(2);
            assertThat(r.getIdFactor()).isEqualTo(10);
        }

        @Test
        void preguntaDadaDeBajaNoSeEncuentra() {
            Pregunta p = Fixtures.pregunta(factor, opcion, 5);
            p.setActivo(false);
            when(preguntaDao.findById(5)).thenReturn(Optional.of(p));

            assertThatThrownBy(() -> service.obtener(5)).isInstanceOf(RecursoNoEncontradoException.class);
        }
    }

    @Nested
    class Crear {
        @Test
        void creaLaPreguntaNormalizandoLosTextos() {
            conFactorYOpcion();
            when(preguntaDao.findByFactorIdAndActivoTrue(10)).thenReturn(List.of());
            when(preguntaDao.save(any(Pregunta.class))).thenAnswer(inv -> inv.getArgument(0));

            PreguntaResponse r = service.crear(requestValido());

            assertThat(r.getNombre()).isEqualTo("NUEVA PREGUNTA");
            assertThat(r.getEnunciado()).isEqualTo("¿ES VERDAD?");
            assertThat(r.getDescripcion()).isNull();
            assertThat(r.getPonderaciones()).extracting(PreguntaResponse.Ponderacion::getValor).containsExactly(10.0, 0.0);
        }

        @Test
        void informaTodosLosCamposObligatoriosJuntos() {
            PreguntaRequest r = new PreguntaRequest();

            assertThatThrownBy(() -> service.crear(r))
                    .isInstanceOfSatisfying(ValidacionException.class, e -> assertThat(e.getErrores()).singleElement()
                            .asString().contains("Competencia", "Factor", "Nombre de pregunta", "Pregunta", "Opción de respuesta"));
            verify(preguntaDao, never()).save(any());
        }

        @Test
        void validaLongitudesMaximas() {
            conFactorYOpcion();
            PreguntaRequest r = requestValido();
            r.setNombre("X".repeat(PreguntaService.MAX_NOMBRE + 1));

            assertThatThrownBy(() -> service.crear(r))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).anyMatch(m -> m.contains("Nombre de pregunta")));
        }

        @Test
        void elFactorDebePertenecerALaCompetencia() {
            conFactorYOpcion();
            PreguntaRequest r = requestValido();
            r.setIdCompetencia(99);

            assertThatThrownBy(() -> service.crear(r))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).contains("El factor seleccionado no pertenece a la competencia seleccionada"));
        }

        @Test
        void elFactorDebeExistir() {
            when(factorDao.findById(10)).thenReturn(Optional.empty());
            when(opcionRespuestaDao.findById(1)).thenReturn(Optional.of(opcion));

            assertThatThrownBy(() -> service.crear(requestValido()))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).contains("El factor seleccionado no existe"));
        }

        @Test
        void laOpcionDeRespuestaDebeExistir() {
            when(factorDao.findById(10)).thenReturn(Optional.of(factor));
            when(opcionRespuestaDao.findById(1)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.crear(requestValido()))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).contains("La opción de respuesta seleccionada no existe"));
        }

        @Test
        void lasPonderacionesDebenSumar10() {
            conFactorYOpcion();
            PreguntaRequest r = requestValido();
            r.setPonderaciones(new ArrayList<>(List.of(new PreguntaRequest.Ponderacion(1, 6.0), new PreguntaRequest.Ponderacion(2, 3.0))));

            assertThatThrownBy(() -> service.crear(r))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).anyMatch(m -> m.contains("deben sumar 10")));
        }

        @Test
        void lasPonderacionesNoPuedenSerNegativas() {
            conFactorYOpcion();
            PreguntaRequest r = requestValido();
            r.setPonderaciones(new ArrayList<>(List.of(new PreguntaRequest.Ponderacion(1, 12.0), new PreguntaRequest.Ponderacion(2, -2.0))));

            assertThatThrownBy(() -> service.crear(r))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).contains("Las ponderaciones deben ser 0 o positivas"));
        }

        @Test
        void todasLasOpcionesDebenTenerPonderacion() {
            conFactorYOpcion();
            PreguntaRequest r = requestValido();
            r.setPonderaciones(new ArrayList<>(List.of(new PreguntaRequest.Ponderacion(1, 10.0))));

            assertThatThrownBy(() -> service.crear(r))
                    .isInstanceOfSatisfying(ValidacionException.class,
                            e -> assertThat(e.getErrores()).anyMatch(m -> m.contains("Ponderación de cada opción")));
        }

        @Test
        void nombreYEnunciadoRepetidosEnElFactorSonConflicto() {
            conFactorYOpcion();
            Pregunta existente = Pregunta.builder().id(7).nombre("NUEVA PREGUNTA").enunciado("¿ES VERDAD?").build();
            when(preguntaDao.findByFactorIdAndActivoTrue(10)).thenReturn(List.of(existente));

            assertThatThrownBy(() -> service.crear(requestValido()))
                    .isInstanceOfSatisfying(ConflictoException.class, e -> assertThat(e.getErrores()).hasSize(2));
        }
    }

    @Nested
    class Modificar {
        @Test
        void modificaManteniendoCompetenciaYFactor() {
            Pregunta p = Fixtures.pregunta(factor, opcion, 5);
            when(preguntaDao.findById(5)).thenReturn(Optional.of(p));
            when(opcionRespuestaDao.findById(1)).thenReturn(Optional.of(opcion));
            when(preguntaDao.findByFactorIdAndActivoTrue(10)).thenReturn(List.of(p));
            when(preguntaDao.save(p)).thenReturn(p);
            PreguntaRequest r = requestValido();
            r.setIdFactor(999);
            r.setPonderaciones(new ArrayList<>(List.of(new PreguntaRequest.Ponderacion(1, 0.0), new PreguntaRequest.Ponderacion(2, 10.0))));

            PreguntaResponse respuesta = service.modificar(5, r);

            assertThat(respuesta.getIdFactor()).isEqualTo(10);
            assertThat(respuesta.getNombre()).isEqualTo("NUEVA PREGUNTA");
            assertThat(p.getValorPonderacion(2)).isEqualTo(10.0);
            assertThat(p.getPonderaciones()).hasSize(2);
        }

        @Test
        void noPuedeRepetirElNombreDeOtraPregunta() {
            Pregunta p = Fixtures.pregunta(factor, opcion, 5);
            Pregunta otra = Pregunta.builder().id(6).nombre("NUEVA PREGUNTA").enunciado("OTRO").build();
            when(preguntaDao.findById(5)).thenReturn(Optional.of(p));
            when(opcionRespuestaDao.findById(1)).thenReturn(Optional.of(opcion));
            when(preguntaDao.findByFactorIdAndActivoTrue(10)).thenReturn(List.of(p, otra));

            assertThatThrownBy(() -> service.modificar(5, requestValido()))
                    .isInstanceOfSatisfying(ConflictoException.class, e -> assertThat(e.getErrores()).hasSize(1));
        }
    }

    @Nested
    class DarDeBaja {
        @Test
        void bajaLogicaYNotificaALosObservadores() {
            Pregunta p = Fixtures.pregunta(factor, opcion, 5);
            when(preguntaDao.findById(5)).thenReturn(Optional.of(p));

            service.darDeBaja(5, "JPEREZ");

            assertThat(p.isActivo()).isFalse();
            assertThat(p.getFechaBaja()).isNotNull();
            verify(preguntaDao).save(p);
            ArgumentCaptor<EventoBaja> evento = ArgumentCaptor.forClass(EventoBaja.class);
            verify(publicadorBajas).notificar(evento.capture());
            assertThat(evento.getValue().getUsuario()).isEqualTo("JPEREZ");
            assertThat(evento.getValue().getEntidad()).isEqualTo("PREGUNTA");
            assertThat(evento.getValue().getFechaHora()).isEqualTo(Fixtures.AHORA);
        }

        @Test
        void preguntaInexistente() {
            when(preguntaDao.findById(5)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.darDeBaja(5, "JPEREZ")).isInstanceOf(RecursoNoEncontradoException.class);
            verifyNoInteractions(publicadorBajas);
        }
    }
}
