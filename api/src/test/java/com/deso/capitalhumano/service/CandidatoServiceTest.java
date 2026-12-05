package com.deso.capitalhumano.service;

import com.deso.capitalhumano.Fixtures;
import com.deso.capitalhumano.dao.CandidatoDao;
import com.deso.capitalhumano.domain.Candidato;
import com.deso.capitalhumano.domain.Genero;
import com.deso.capitalhumano.domain.TipoDocumento;
import com.deso.capitalhumano.dto.candidato.CandidatoResponse;
import com.deso.capitalhumano.dto.candidato.ResultadoImportacionResponse;
import com.deso.capitalhumano.exception.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidatoServiceTest {

    private static final String ENCABEZADO = "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n";

    @Mock
    private CandidatoDao candidatoDao;

    private CandidatoService service;

    @BeforeEach
    void setUp() {
        service = new CandidatoService(candidatoDao);
    }

    private static InputStream csv(String filas) {
        return new ByteArrayInputStream((ENCABEZADO + filas).getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void buscarNormalizaLosFiltros() {
        Candidato garcia = Fixtures.candidato(1, "GARCIA", "LUIS");
        when(candidatoDao.buscar("GAR", "", "")).thenReturn(List.of(garcia));

        List<CandidatoResponse> r = service.buscar(" gar ", null, null);

        assertThat(r).singleElement().satisfies(c -> assertThat(c.getTipoDoc()).isEqualTo("DNI"));
    }

    @Test
    void importaCreaActualizaYElimina() {
        Candidato existente = Fixtures.candidato(2, "LOPEZ", "PEDRO");
        existente.setNroCandidato("00124");
        Candidato aEliminar = Fixtures.candidato(3, "TORRES", "ROSA");
        aEliminar.setNroCandidato("00126");
        when(candidatoDao.findByTipoDocAndNroDoc(any(), anyString())).thenReturn(Optional.empty());
        when(candidatoDao.findByNroCandidato("00200")).thenReturn(Optional.empty());
        when(candidatoDao.findByNroCandidato("00124")).thenReturn(Optional.of(existente));
        when(candidatoDao.findByNroCandidato("00126")).thenReturn(Optional.of(aEliminar));
        when(candidatoDao.findByNroCandidato("00999")).thenReturn(Optional.empty());

        ResultadoImportacionResponse r = service.importar(csv("""
                00200;perez;juana;40111222;dni;1999-05-01;m;argentina;JPerez@Mail.com;universitario;False
                00124;lopez;pedro jose;31234567;DNI;;;;;;FALSE

                00126;torres;rosa;39876543;DNI;1996-01-30;M;ARGENTINA;;;True
                00999;nadie;nadie;1;DNI;;;;;;true
                """));

        assertThat(r).isEqualTo(new ResultadoImportacionResponse(1, 1, 1));
        assertThat(existente.getNombre()).isEqualTo("PEDRO JOSE");
        assertThat(aEliminar.isActivo()).isFalse();
        ArgumentCaptor<Candidato> guardados = ArgumentCaptor.forClass(Candidato.class);
        verify(candidatoDao, times(3)).save(guardados.capture());
        Candidato nuevo = guardados.getAllValues().get(0);
        assertThat(nuevo.getApellido()).isEqualTo("PEREZ");
        assertThat(nuevo.getTipoDoc()).isEqualTo(TipoDocumento.DNI);
        assertThat(nuevo.getGenero()).isEqualTo(Genero.M);
        assertThat(nuevo.getFechaNacimiento()).isEqualTo(LocalDate.of(1999, 5, 1));
        assertThat(nuevo.getEmail()).isEqualTo("jperez@mail.com");
    }

    @Test
    void siHayFilasConErroresNoImportaNadaEInformaTodas() {
        when(candidatoDao.findByTipoDocAndNroDoc(any(), anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.importar(csv("""
                00200;PEREZ;JUANA;40111222;DNI;01/05/1999;M;;;;False
                00201;;;40111223;XX;;Z;;;;quizas
                00202;GOMEZ
                00203;A;B;1;DNI;;;;;;False
                00203;A;B;2;DNI;;;;;;False
                """)))
                .isInstanceOfSatisfying(ValidacionException.class, e -> assertThat(e.getErrores()).containsExactly(
                        "Línea 2: fecha de nacimiento inválida (formato aaaa-mm-dd): 01/05/1999",
                        "Línea 3: faltan datos obligatorios (Apellido, Nombre)",
                        "Línea 4: se esperaban 11 columnas y hay 2",
                        "Línea 6: el número de candidato 00203 está repetido en el archivo"));
        verify(candidatoDao, never()).save(any());
    }

    @Test
    void valoresInvalidosDeTipoGeneroYEliminado() {
        assertThatThrownBy(() -> service.importar(csv("00201;A;B;1;XX;;;;;;False\n")))
                .hasMessageContaining("Tipo documento inválido: XX");
        assertThatThrownBy(() -> service.importar(csv("00201;A;B;1;DNI;;Z;;;;False\n")))
                .hasMessageContaining("Género inválido: Z");
        assertThatThrownBy(() -> service.importar(csv("00201;A;B;1;DNI;;;;;;quizas\n")))
                .hasMessageContaining("Eliminado debe ser True o False");
    }

    @Test
    void elDocumentoNoPuedeSerDeOtroCandidato() {
        Candidato otro = Fixtures.candidato(9, "OTRO", "OTRO");
        when(candidatoDao.findByTipoDocAndNroDoc(TipoDocumento.DNI, "123")).thenReturn(Optional.of(otro));

        assertThatThrownBy(() -> service.importar(csv("00201;A;B;123;DNI;;;;;;False\n")))
                .hasMessageContaining("pertenece al candidato " + otro.getNroCandidato());
    }

    @Test
    void archivoVacioOSinFilas() {
        assertThatThrownBy(() -> service.importar(new ByteArrayInputStream(new byte[0])))
                .hasMessage("El archivo está vacío");
        assertThatThrownBy(() -> service.importar(csv("\n")))
                .hasMessage("El archivo no contiene candidatos para importar");
    }
}
