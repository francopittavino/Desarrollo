package com.deso.capitalhumano.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** CU025 - Evaluar a candidatos. */
@Service
@RequiredArgsConstructor
public class EvaluacionService {

    private static final DateTimeFormatter FORMATO_ARCHIVO = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm");
    private static final DateTimeFormatter FORMATO_TITULO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final EvaluacionDao evaluacionDao;
    private final PuestoDao puestoDao;
    private final CandidatoDao candidatoDao;
    private final ConsultorDao consultorDao;
    private final GeneradorClaves generadorClaves;
    private final ExportadorExcel exportadorExcel;
    private final ConfiguracionCuestionario configuracion;
    private final Clock reloj;

    /**
     * Pasos 4 a 6: verifica que se haya seleccionado al menos un candidato (4.A) y que ninguno
     * tenga cuestionarios activos o en proceso (6.A).
     */
    @Transactional(readOnly = true)
    public void verificarCandidatos(List<Integer> idsCandidatos) {
        buscarCandidatosEvaluables(idsCandidatos);
    }

    /** Pasos 8 y 9: competencias del puesto con su ponderación y las que no se pueden evaluar (9.A). */
    @Transactional(readOnly = true)
    public CompetenciasPuestoResponse obtenerCompetenciasPuesto(Integer idPuesto) {
        return CompetenciasPuestoResponse.desde(buscarPuesto(idPuesto));
    }

    /** Paso 11: lista de candidatos a evaluar con su clave de ingreso generada al azar. */
    @Transactional(readOnly = true)
    public List<CandidatoClaveResponse> generarClaves(List<Integer> idsCandidatos) {
        List<Candidato> candidatos = buscarCandidatosEvaluables(idsCandidatos);
        Set<String> usadas = new HashSet<>();
        return candidatos.stream()
                .map(c -> CandidatoClaveResponse.desde(c, claveNoRepetida(usadas)))
                .toList();
    }

    /**
     * Pasos 12 y 13: guarda la evaluación y crea un cuestionario en estado "Activo" para cada
     * candidato, con la clave que se le mostró al consultor.
     */
    @Transactional
    public EvaluacionResponse crearEvaluacion(CrearEvaluacionRequest request, Integer idConsultor) {
        new Validador().obligatorio(request.getIdPuesto(), "Función o puesto").validar();
        Puesto puesto = buscarPuesto(request.getIdPuesto());
        List<String> noEvaluables = puesto.getCompetenciasNoEvaluables();
        if (!noEvaluables.isEmpty()) {
            throw new ConflictoException("Las siguientes competencias del puesto no pueden ser evaluadas: "
                    + String.join(", ", noEvaluables));
        }
        List<CrearEvaluacionRequest.CandidatoClave> seleccionados = Optional.ofNullable(request.getCandidatos()).orElse(List.of());
        Map<Integer, String> claves = seleccionados.stream()
                .filter(c -> c.getIdCandidato() != null)
                .collect(Collectors.toMap(CrearEvaluacionRequest.CandidatoClave::getIdCandidato,
                        c -> Validador.mayusculas(c.getClave()), (a, b) -> a, LinkedHashMap::new));
        if (claves.values().stream().anyMatch(c -> !GeneradorClaves.esValida(c))) {
            throw new ValidacionException("Las claves de ingreso deben tener 8 caracteres con letras y dígitos");
        }
        if (new HashSet<>(claves.values()).size() != claves.size()) {
            throw new ValidacionException("Las claves de ingreso no pueden repetirse");
        }
        List<Candidato> candidatos = buscarCandidatosEvaluables(new ArrayList<>(claves.keySet()));
        Consultor consultor = consultorDao.findById(idConsultor)
                .orElseThrow(() -> RecursoNoEncontradoException.de("un consultor", idConsultor));

        Evaluacion evaluacion = Evaluacion.builder()
                .puesto(puesto)
                .consultor(consultor)
                .fechaCreacion(LocalDateTime.now(reloj))
                .bloqueTamanio(configuracion.getPreguntasPorBloque())
                .build();
        candidatos.forEach(c -> evaluacion.crearCuestionario(c, claves.get(c.getId()),
                configuracion.getTiempoMaxMinutos(), configuracion.getAccesosMaximos()));
        return EvaluacionResponse.desde(evaluacionDao.save(evaluacion));
    }

    /** Pasos 14 a 17: Excel con los candidatos y sus claves, llamado aaaa-mm-dd-hh-mm-NombreFunción.xls. */
    @Transactional(readOnly = true)
    public ArchivoGenerado exportarClaves(Integer idEvaluacion) {
        Evaluacion evaluacion = evaluacionDao.findById(idEvaluacion)
                .orElseThrow(() -> RecursoNoEncontradoException.de("una evaluación", idEvaluacion));
        List<CandidatoClaveResponse> candidatos = evaluacion.getCuestionarios().stream()
                .map(c -> CandidatoClaveResponse.desde(c.getCandidato(), c.getClave()))
                .sorted(Comparator.comparing(CandidatoClaveResponse::getApellido).thenComparing(CandidatoClaveResponse::getNombre))
                .toList();
        Puesto puesto = evaluacion.getPuesto();
        String titulo = "Evaluación N° " + evaluacion.getId() + " - " + puesto.getNombre() + " (" + puesto.getEmpresa().getNombre()
                + ") - " + evaluacion.getFechaCreacion().format(FORMATO_TITULO);
        String nombre = evaluacion.getFechaCreacion().format(FORMATO_ARCHIVO) + "-"
                + puesto.getNombre().replaceAll("[\\\\/:*?\"<>|]", "").trim() + ".xls";
        return new ArchivoGenerado(nombre, exportadorExcel.exportarClaves(titulo, candidatos));
    }

    // ======================= auxiliares =======================

    private List<Candidato> buscarCandidatosEvaluables(List<Integer> idsCandidatos) {
        List<Integer> ids = Optional.ofNullable(idsCandidatos).orElse(List.of()).stream()
                .filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            throw new ValidacionException("Debe seleccionar uno o más candidatos");
        }
        Map<Integer, Candidato> encontrados = candidatoDao.findAllById(ids).stream()
                .filter(Candidato::isActivo)
                .collect(Collectors.toMap(Candidato::getId, Function.identity()));
        if (encontrados.size() != ids.size()) {
            throw new RecursoNoEncontradoException("Alguno de los candidatos seleccionados no existe");
        }
        List<Candidato> candidatos = ids.stream().map(encontrados::get).toList();
        List<String> conCuestionario = candidatos.stream()
                .filter(Candidato::tieneCuestionarioActivo)
                .map(Candidato::getNombreCompleto)
                .toList();
        if (!conCuestionario.isEmpty()) {
            throw new ConflictoException("Los siguientes candidatos poseen cuestionarios activos o en proceso y no pueden ser "
                    + "evaluados nuevamente: " + String.join("; ", conCuestionario));
        }
        return candidatos;
    }

    private Puesto buscarPuesto(Integer idPuesto) {
        return puestoDao.findById(idPuesto)
                .filter(Puesto::isActivo)
                .orElseThrow(() -> RecursoNoEncontradoException.de("un puesto", idPuesto));
    }

    private String claveNoRepetida(Set<String> usadas) {
        String clave;
        do {
            clave = generadorClaves.generar();
        } while (!usadas.add(clave));
        return clave;
    }
}
