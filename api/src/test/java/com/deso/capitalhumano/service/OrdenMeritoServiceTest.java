package com.deso.capitalhumano.service;

import com.deso.capitalhumano.Fixtures;
import com.deso.capitalhumano.dao.EvaluacionDao;
import com.deso.capitalhumano.dao.PuestoDao;
import com.deso.capitalhumano.domain.*;
import com.deso.capitalhumano.dto.evaluacion.EvaluacionResponse;
import com.deso.capitalhumano.dto.reporte.OrdenMeritoResponse;
import com.deso.capitalhumano.dto.reporte.PuestoEvaluadoResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenMeritoServiceTest {

    @Mock
    private PuestoDao puestoDao;
    @Mock
    private EvaluacionDao evaluacionDao;

    private OrdenMeritoService service;
    private Puesto puesto;
    private Evaluacion evaluacion;

    @BeforeEach
    void setUp() {
        service = new OrdenMeritoService(puestoDao, evaluacionDao);
        puesto = Fixtures.puesto(Fixtures.competenciaEvaluable(1, "LIDERAZGO", Fixtures.opcionVerdaderoFalso()));
        evaluacion = Fixtures.evaluacion(puesto, Fixtures.AHORA);
    }

    /** Completa el cuestionario respondiendo VERDADERO (10) o FALSO (0) a todas las preguntas. */
    private Cuestionario completo(Candidato candidato, int... items) {
        Cuestionario c = Fixtures.cuestionario(evaluacion, candidato);
        c.registrarAcceso(Fixtures.AHORA);
        c.iniciar(puesto.getCompetencias().get(0).getFactores().get(0).getPreguntas(), 2, Fixtures.AHORA);
        Fixtures.numerarPreguntas(c);
        c.responder(Map.of(c.getPreguntas().get(0).getId(), items[0], c.getPreguntas().get(1).getId(), items[1]));
        c.finalizar(Fixtures.AHORA.plusMinutes(30));
        return c;
    }

    @Test
    void buscarPuestosRequiereAlMenosUnCriterio() {
        assertThatThrownBy(() -> service.buscarPuestos(null, " ", ""))
                .isInstanceOf(ValidacionException.class);
    }

    @Test
    void buscarPuestosCuentaCandidatosYCompletos() {
        completo(Fixtures.candidato(1, "GARCIA", "LUIS"), 1, 1);
        Fixtures.cuestionario(evaluacion, Fixtures.candidato(2, "LOPEZ", "PEDRO"));
        when(puestoDao.buscar("", "ENC", "")).thenReturn(List.of(puesto));
        when(evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(1)).thenReturn(List.of(evaluacion));

        List<PuestoEvaluadoResponse> r = service.buscarPuestos(null, "enc", null);

        assertThat(r).singleElement().satisfies(p -> {
            assertThat(p.getCandidatos()).isEqualTo(2);
            assertThat(p.getEvaluacionesCompletas()).isEqualTo(1);
            assertThat(p.getEmpresa()).isEqualTo("LOOPCORTEX");
        });
    }

    @Test
    void puestoSinEvaluaciones() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(1)).thenReturn(List.of());

        assertThatThrownBy(() -> service.listarEvaluaciones(1))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El puesto no posee evaluaciones");
        assertThatThrownBy(() -> service.emitir(1, null)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void listaLasEvaluacionesDelPuesto() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(1)).thenReturn(List.of(evaluacion));

        assertThat(service.listarEvaluaciones(1)).extracting(EvaluacionResponse::getId).containsExactly(1);
    }

    @Test
    void puestoInexistente() {
        when(puestoDao.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.emitir(1, null)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void ordenDeMeritoConLosTresGrupos() {
        completo(Fixtures.candidato(1, "GARCIA", "LUIS"), 1, 2);   // 5 puntos: alcanza el mínimo (5)
        completo(Fixtures.candidato(2, "LOPEZ", "PEDRO"), 1, 1);   // 10 puntos
        completo(Fixtures.candidato(3, "MARTINEZ", "ANA"), 2, 2);  // 0 puntos: no alcanza
        Fixtures.cuestionario(evaluacion, Fixtures.candidato(4, "TORRES", "ROSA"));
        Cuestionario sinContestar = Fixtures.cuestionario(evaluacion, Fixtures.candidato(5, "SOSA", "MARTIN"));
        sinContestar.verificarVencimiento(Fixtures.AHORA.plusDays(10), 7);
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(1)).thenReturn(List.of(evaluacion));

        OrdenMeritoResponse r = service.emitir(1, List.of());

        assertThat(r.getEvaluaciones()).isEqualTo("TODAS");
        assertThat(r.getAlcanzaron()).extracting(OrdenMeritoResponse.Item::getApellido).containsExactly("LOPEZ", "GARCIA");
        assertThat(r.getAlcanzaron()).extracting(OrdenMeritoResponse.Item::getPosicion).containsExactly(1, 2);
        assertThat(r.getAlcanzaron().get(0).getPuntaje()).isEqualTo(10.0);
        assertThat(r.getAlcanzaron().get(0).getFechaFin()).isEqualTo(Fixtures.AHORA.plusMinutes(30));
        assertThat(r.getAlcanzaron().get(0).getUltimoIngreso()).isNull();
        assertThat(r.getNoAlcanzaron()).extracting(OrdenMeritoResponse.Item::getApellido).containsExactly("MARTINEZ");
        assertThat(r.getPorEstado()).extracting(OrdenMeritoResponse.Grupo::getEstado).containsExactly("ACTIVO", "SIN CONTESTAR");
        assertThat(r.getPorEstado().get(0).getCandidatos()).singleElement()
                .satisfies(i -> assertThat(i.getPuntaje()).isNull());
    }

    @Test
    void emiteSoloConLasEvaluacionesSeleccionadas() {
        Evaluacion otra = Evaluacion.builder().id(2).puesto(puesto).fechaCreacion(Fixtures.AHORA).bloqueTamanio(2).build();
        completo(Fixtures.candidato(1, "GARCIA", "LUIS"), 1, 1);
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(1)).thenReturn(List.of(evaluacion, otra));

        OrdenMeritoResponse r = service.emitir(1, List.of(1));

        assertThat(r.getEvaluaciones()).isEqualTo("N° 1");
        assertThat(r.getAlcanzaron()).hasSize(1);
    }

    @Test
    void evaluacionDeOtroPuesto() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(evaluacionDao.findByPuestoIdOrderByFechaCreacionDesc(1)).thenReturn(List.of(evaluacion));

        assertThatThrownBy(() -> service.emitir(1, List.of(1, 77))).isInstanceOf(ValidacionException.class);
    }
}
