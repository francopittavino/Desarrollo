package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.CompetenciaDao;
import com.deso.capitalhumano.domain.Competencia;
import com.deso.capitalhumano.domain.TipoCompetencia;
import com.deso.capitalhumano.dto.competencia.CompetenciaRequest;
import com.deso.capitalhumano.dto.competencia.CompetenciaResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** CU012 Gestión de competencias (búsqueda) y CU013 Dar de alta competencia. */
@Service
@RequiredArgsConstructor
public class CompetenciaService {

    public static final int MAX_CODIGO = 20;
    public static final int MAX_NOMBRE = 100;
    public static final int MAX_DESCRIPCION = 300;

    private final CompetenciaDao competenciaDao;

    /** CU012 paso 3: sin nombre devuelve todas las competencias. */
    @Transactional(readOnly = true)
    public List<CompetenciaResponse> buscar(String nombre) {
        return competenciaDao.findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(Validador.mayusculas(nombre)).stream()
                .map(CompetenciaResponse::desde)
                .toList();
    }

    /** CU013. */
    @Transactional
    public CompetenciaResponse crear(CompetenciaRequest request) {
        String codigo = Validador.mayusculas(request.getCodigo());
        String nombre = Validador.mayusculas(request.getNombre());
        String descripcion = Validador.mayusculas(request.getDescripcion());
        Optional<TipoCompetencia> tipo = Arrays.stream(TipoCompetencia.values())
                .filter(t -> t.name().equalsIgnoreCase(request.getTipo()))
                .findFirst();

        new Validador()
                .obligatorio(codigo, "Código")
                .obligatorio(nombre, "Nombre")
                .obligatorio(descripcion, "Descripción")
                .obligatorio(tipo.orElse(null), "Tipo")
                .largoMaximo(codigo, MAX_CODIGO, "Código")
                .largoMaximo(nombre, MAX_NOMBRE, "Nombre")
                .largoMaximo(descripcion, MAX_DESCRIPCION, "Descripción")
                .validar();

        // 2.B: el código y/o nombre ya existe
        List<String> existentes = new ArrayList<>();
        if (competenciaDao.existsByCodigoIgnoreCase(codigo)) {
            existentes.add("Ya existe una competencia con el código " + codigo);
        }
        if (competenciaDao.existsByNombreIgnoreCase(nombre)) {
            existentes.add("Ya existe una competencia con el nombre " + nombre);
        }
        if (!existentes.isEmpty()) {
            throw new ConflictoException(existentes);
        }

        Competencia competencia = Competencia.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .tipo(tipo.orElseThrow())
                .build();
        return CompetenciaResponse.desde(competenciaDao.save(competencia));
    }
}
