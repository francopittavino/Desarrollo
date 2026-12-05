package com.deso.capitalhumano.service;

import com.deso.capitalhumano.Fixtures;
import com.deso.capitalhumano.config.ConfiguracionCuestionario;
import com.deso.capitalhumano.dao.CandidatoDao;
import com.deso.capitalhumano.dao.ConsultorDao;
import com.deso.capitalhumano.dao.EvaluacionDao;
import com.deso.capitalhumano.dao.PuestoDao;
import com.deso.capitalhumano.domain.*;
import com.deso.capitalhumano.dto.ArchivoGenerado;
import com.deso.capitalhumano.dto.evaluacion.CandidatoClaveResponse;
import com.deso.capitalhumano.dto.evaluacion.CompetenciasPuestoResponse;
import com.deso.capitalhumano.dto.evaluacion.CrearEvaluacionRequest;
import com.deso.capitalhumano.dto.evaluacion.EvaluacionResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import com.deso.capitalhumano.exception.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluacionServiceTest {

    @Mock
    private EvaluacionDao evaluacionDao;
    @Mock
    private PuestoDao puestoDao;
    @Mock
    private CandidatoDao candidatoDao;
    @Mock
    private ConsultorDao consultorDao;
    @Mock
    private GeneradorClaves generadorClaves;
    @Mock
    private ExportadorExcel exportadorExcel;

    private EvaluacionService service;
    private Puesto puesto;
    private Candidato garcia;
    private Candidato lopez;

    @BeforeEach
    void setUp() {
        service = new EvaluacionService(evaluacionDao, puestoDao, candidatoDao, consultorDao, generadorClaves,
                exportadorExcel, new ConfiguracionCuestionario(), Fixtures.RELOJ);
        OpcionDeRespuesta opcion = Fixtures.opcionVerdaderoFalso();
        puesto = Fixtures.puesto(Fixtures.competenciaEvaluable(1, "LIDERAZGO", opcion));
        garcia = Fixtures.candidato(1, "GARCIA", "LUIS");
        lopez = Fixtures.candidato(2, "LOPEZ", "PEDRO");
    }

    @Test
    void debeSeleccionarAlMenosUnCandidato() {
        assertThatThrownBy(() -> service.verificarCandidatos(List.of()))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("Debe seleccionar uno o más candidatos");
        assertThatThrownBy(() -> service.verificarCandidatos(null)).isInstanceOf(ValidacionException.class);
    }

    @Test
    void candidatoInexistenteOInactivo() {
        lopez.setActivo(false);
        when(candidatoDao.findAllById(List.of(1, 2))).thenReturn(List.of(garcia, lopez));

        assertThatThrownBy(() -> service.verificarCandidatos(List.of(1, 2))).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void candidatosConCuestionarioActivoNoPuedenEvaluarse() {
        Fixtures.cuestionario(Fixtures.evaluacion(puesto, Fixtures.AHORA), lopez);
        when(candidatoDao.findAllById(List.of(1, 2))).thenReturn(List.of(garcia, lopez));

        assertThatThrownBy(() -> service.verificarCandidatos(List.of(1, 2)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("LOPEZ")
                .hasMessageNotContaining("GARCIA");
    }

    @Test
    void candidatoConCuestionarioFinalizadoPuedeEvaluarseOtraVez() {
        Cuestionario c = Fixtures.cuestionario(Fixtures.evaluacion(puesto, Fixtures.AHORA), garcia);
        c.verificarVencimiento(Fixtures.AHORA.plusDays(30), 7);
        when(candidatoDao.findAllById(List.of(1))).thenReturn(List.of(garcia));

        service.verificarCandidatos(List.of(1, 1));
    }

    @Test
    void competenciasDelPuestoConLasNoEvaluables() {
        puesto.agregarCaracteristica(Fixtures.competencia(9, "NEGOCIACIÓN"), 6.0);
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));

        CompetenciasPuestoResponse r = service.obtenerCompetenciasPuesto(1);

        assertThat(r.getCompetencias()).hasSize(2);
        assertThat(r.getNoEvaluables()).containsExactly("NEGOCIACIÓN");
    }

    @Test
    void puestoInexistente() {
        when(puestoDao.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerCompetenciasPuesto(1)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void generaUnaClaveDistintaParaCadaCandidato() {
        when(candidatoDao.findAllById(List.of(1, 2))).thenReturn(List.of(garcia, lopez));
        when(generadorClaves.generar()).thenReturn("AAAA1111", "AAAA1111", "BBBB2222");

        List<CandidatoClaveResponse> r = service.generarClaves(List.of(1, 2));

        assertThat(r).extracting(CandidatoClaveResponse::getClave).containsExactly("AAAA1111", "BBBB2222");
        assertThat(r).extracting(CandidatoClaveResponse::getApellido).containsExactly("GARCIA", "LOPEZ");
    }

    @Test
    void creaLaEvaluacionConCuestionariosActivos() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(candidatoDao.findAllById(List.of(1, 2))).thenReturn(List.of(garcia, lopez));
        when(consultorDao.findById(1)).thenReturn(Optional.of(Fixtures.consultor()));
        when(evaluacionDao.save(any(Evaluacion.class))).thenAnswer(inv -> inv.getArgument(0));
        CrearEvaluacionRequest request = new CrearEvaluacionRequest(1, List.of(
                new CrearEvaluacionRequest.CandidatoClave(1, "abcd2345"),
                new CrearEvaluacionRequest.CandidatoClave(2, "WXYZ6789")));

        EvaluacionResponse r = service.crearEvaluacion(request, 1);

        assertThat(r.getCantCandidatos()).isEqualTo(2);
        ArgumentCaptor<Evaluacion> guardada = ArgumentCaptor.forClass(Evaluacion.class);
        verify(evaluacionDao).save(guardada.capture());
        Evaluacion e = guardada.getValue();
        assertThat(e.getFechaCreacion()).isEqualTo(Fixtures.AHORA);
        assertThat(e.getBloqueTamanio()).isEqualTo(4);
        assertThat(e.getCuestionarios()).allSatisfy(c -> {
            assertThat(c.getNombreEstado()).isEqualTo("ACTIVO");
            assertThat(c.getAccesosMaximos()).isEqualTo(5);
            assertThat(c.getTiempoMax()).isEqualTo(60);
        });
        assertThat(e.getCuestionarios()).extracting(Cuestionario::getClave).containsExactly("ABCD2345", "WXYZ6789");
    }

    @Test
    void noSeCreaSiElPuestoTieneCompetenciasNoEvaluables() {
        puesto.agregarCaracteristica(Fixtures.competencia(9, "NEGOCIACIÓN"), 6.0);
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        CrearEvaluacionRequest request = new CrearEvaluacionRequest(1, List.of(new CrearEvaluacionRequest.CandidatoClave(1, "ABCD2345")));

        assertThatThrownBy(() -> service.crearEvaluacion(request, 1))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("NEGOCIACIÓN");
        verify(evaluacionDao, never()).save(any());
    }

    @Test
    void elPuestoEsObligatorio() {
        assertThatThrownBy(() -> service.crearEvaluacion(new CrearEvaluacionRequest(), 1))
                .isInstanceOf(ValidacionException.class)
                .hasMessageContaining("Función o puesto");
    }

    @Test
    void lasClavesDebenTenerElFormatoCorrecto() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        CrearEvaluacionRequest request = new CrearEvaluacionRequest(1, List.of(new CrearEvaluacionRequest.CandidatoClave(1, "ABCDEFGH")));

        assertThatThrownBy(() -> service.crearEvaluacion(request, 1))
                .isInstanceOf(ValidacionException.class)
                .hasMessageContaining("8 caracteres");
    }

    @Test
    void lasClavesNoPuedenRepetirse() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        CrearEvaluacionRequest request = new CrearEvaluacionRequest(1, List.of(
                new CrearEvaluacionRequest.CandidatoClave(1, "ABCD2345"),
                new CrearEvaluacionRequest.CandidatoClave(2, "ABCD2345")));

        assertThatThrownBy(() -> service.crearEvaluacion(request, 1))
                .isInstanceOf(ValidacionException.class)
                .hasMessageContaining("repetirse");
    }

    @Test
    void consultorInexistente() {
        when(puestoDao.findById(1)).thenReturn(Optional.of(puesto));
        when(candidatoDao.findAllById(List.of(1))).thenReturn(List.of(garcia));
        when(consultorDao.findById(1)).thenReturn(Optional.empty());
        CrearEvaluacionRequest request = new CrearEvaluacionRequest(1, List.of(new CrearEvaluacionRequest.CandidatoClave(1, "ABCD2345")));

        assertThatThrownBy(() -> service.crearEvaluacion(request, 1)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void exportaLasClavesConElNombreDeArchivoDelCU() {
        Evaluacion e = Fixtures.evaluacion(puesto, Fixtures.AHORA);
        Fixtures.cuestionario(e, lopez);
        Fixtures.cuestionario(e, garcia);
        when(evaluacionDao.findById(1)).thenReturn(Optional.of(e));
        when(exportadorExcel.exportarClaves(anyString(), anyList())).thenReturn(new byte[]{1, 2});

        ArchivoGenerado archivo = service.exportarClaves(1);

        assertThat(archivo.getNombre()).isEqualTo("2026-12-01-10-00-ENCARGADO.xls");
        assertThat(archivo.getContenido()).containsExactly(1, 2);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CandidatoClaveResponse>> lista = ArgumentCaptor.forClass(List.class);
        verify(exportadorExcel).exportarClaves(eq("Evaluación N° 1 - ENCARGADO (LOOPCORTEX) - 01/12/2026 10:00"), lista.capture());
        assertThat(lista.getValue()).extracting(CandidatoClaveResponse::getApellido).containsExactly("GARCIA", "LOPEZ");
    }

    @Test
    void exportarEvaluacionInexistente() {
        when(evaluacionDao.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.exportarClaves(1)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
