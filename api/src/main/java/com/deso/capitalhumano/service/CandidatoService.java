package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.CandidatoDao;
import com.deso.capitalhumano.domain.Candidato;
import com.deso.capitalhumano.domain.Genero;
import com.deso.capitalhumano.domain.TipoDocumento;
import com.deso.capitalhumano.dto.candidato.CandidatoResponse;
import com.deso.capitalhumano.dto.candidato.ResultadoImportacionResponse;
import com.deso.capitalhumano.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Búsqueda de candidatos (CU025) y CU006 Importar candidatos desde un archivo CSV. */
@Service
@RequiredArgsConstructor
public class CandidatoService {

    /** CU006: columnas del CSV, separadas por punto y coma. */
    public static final String SEPARADOR = ";";
    public static final int CANT_COLUMNAS = 11;

    private final CandidatoDao candidatoDao;

    /** CU025 paso 3: filtros apellido, nombre y número de candidato (criterio "contiene"). */
    @Transactional(readOnly = true)
    public List<CandidatoResponse> buscar(String apellido, String nombre, String nroCandidato) {
        return candidatoDao.buscar(Validador.mayusculas(apellido), Validador.mayusculas(nombre), Validador.mayusculas(nroCandidato))
                .stream()
                .map(CandidatoResponse::desde)
                .toList();
    }

    /**
     * CU006 paso 4. La primera fila trae los nombres de las columnas; la clave única de cada fila
     * es el número de candidato. Si alguna fila tiene errores no se importa nada y se informan
     * todos los errores encontrados.
     */
    @Transactional
    public ResultadoImportacionResponse importar(InputStream archivo) {
        List<FilaCandidato> filas = leer(archivo);
        int creados = 0;
        int actualizados = 0;
        int eliminados = 0;
        for (FilaCandidato fila : filas) {
            Optional<Candidato> existente = candidatoDao.findByNroCandidato(fila.nroCandidato());
            if (fila.eliminado()) {
                if (existente.isPresent() && existente.get().isActivo()) {
                    existente.get().setActivo(false);
                    candidatoDao.save(existente.get());
                    eliminados++;
                }
            } else if (existente.isPresent()) {
                candidatoDao.save(fila.copiarEn(existente.get()));
                actualizados++;
            } else {
                candidatoDao.save(fila.copiarEn(new Candidato()));
                creados++;
            }
        }
        return new ResultadoImportacionResponse(creados, actualizados, eliminados);
    }

    private List<FilaCandidato> leer(InputStream archivo) {
        List<FilaCandidato> filas = new ArrayList<>();
        List<String> errores = new ArrayList<>();
        Set<String> nrosCandidato = new HashSet<>();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {
            String encabezado = lector.readLine();
            if (encabezado == null || encabezado.isBlank()) {
                throw new ValidacionException("El archivo está vacío");
            }
            String linea;
            int nroLinea = 1;
            while ((linea = lector.readLine()) != null) {
                nroLinea++;
                if (linea.isBlank()) {
                    continue;
                }
                try {
                    FilaCandidato fila = FilaCandidato.parsear(linea);
                    if (!nrosCandidato.add(fila.nroCandidato())) {
                        throw new IllegalArgumentException("el número de candidato " + fila.nroCandidato() + " está repetido en el archivo");
                    }
                    verificarDocumento(fila);
                    filas.add(fila);
                } catch (IllegalArgumentException e) {
                    errores.add("Línea " + nroLinea + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new ValidacionException("No se pudo leer el archivo");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        if (filas.isEmpty()) {
            throw new ValidacionException("El archivo no contiene candidatos para importar");
        }
        return filas;
    }

    /** El tipo y número de documento no pueden pertenecer a otro candidato. */
    private void verificarDocumento(FilaCandidato fila) {
        candidatoDao.findByTipoDocAndNroDoc(fila.tipoDoc(), fila.nroDoc())
                .filter(c -> !c.getNroCandidato().equals(fila.nroCandidato()))
                .ifPresent(c -> {
                    throw new IllegalArgumentException("el documento " + fila.tipoDoc() + " " + fila.nroDoc()
                            + " pertenece al candidato " + c.getNroCandidato());
                });
    }

    /** Una fila del CSV ya validada. */
    record FilaCandidato(String nroCandidato, String apellido, String nombre, String nroDoc, TipoDocumento tipoDoc,
                         LocalDate fechaNacimiento, Genero genero, String nacionalidad, String email,
                         String escolaridad, boolean eliminado) {

        static FilaCandidato parsear(String linea) {
            String[] c = linea.replace("﻿", "").split(SEPARADOR, -1);
            if (c.length != CANT_COLUMNAS) {
                throw new IllegalArgumentException("se esperaban " + CANT_COLUMNAS + " columnas y hay " + c.length);
            }
            String nroCandidato = c[0].trim();
            String apellido = Validador.mayusculas(c[1]);
            String nombre = Validador.mayusculas(c[2]);
            String nroDoc = Validador.mayusculas(c[3]);
            List<String> faltantes = new ArrayList<>();
            if (nroCandidato.isEmpty()) faltantes.add("Nro candidato");
            if (apellido.isEmpty()) faltantes.add("Apellido");
            if (nombre.isEmpty()) faltantes.add("Nombre");
            if (nroDoc.isEmpty()) faltantes.add("Nro documento");
            if (c[4].isBlank()) faltantes.add("Tipo documento");
            if (c[10].isBlank()) faltantes.add("Eliminado");
            if (!faltantes.isEmpty()) {
                throw new IllegalArgumentException("faltan datos obligatorios (" + String.join(", ", faltantes) + ")");
            }
            return new FilaCandidato(nroCandidato, apellido, nombre, nroDoc,
                    enumerado(TipoDocumento.class, c[4], "Tipo documento"),
                    fecha(c[5]),
                    c[6].isBlank() ? null : enumerado(Genero.class, c[6], "Género"),
                    Validador.mayusculasOpcional(c[7]),
                    c[8].isBlank() ? null : c[8].trim().toLowerCase(),
                    Validador.mayusculasOpcional(c[9]),
                    booleano(c[10]));
        }

        Candidato copiarEn(Candidato candidato) {
            candidato.setNroCandidato(nroCandidato);
            candidato.setApellido(apellido);
            candidato.setNombre(nombre);
            candidato.setNroDoc(nroDoc);
            candidato.setTipoDoc(tipoDoc);
            candidato.setFechaNacimiento(fechaNacimiento);
            candidato.setGenero(genero);
            candidato.setNacionalidad(nacionalidad);
            candidato.setEmail(email);
            candidato.setEscolaridad(escolaridad);
            candidato.setActivo(true);
            return candidato;
        }

        private static <E extends Enum<E>> E enumerado(Class<E> tipo, String valor, String campo) {
            return Arrays.stream(tipo.getEnumConstants())
                    .filter(e -> e.name().equalsIgnoreCase(valor.trim()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(campo + " inválido: " + valor.trim()));
        }

        /** Formato aaaa-mm-dd. */
        private static LocalDate fecha(String valor) {
            if (valor.isBlank()) {
                return null;
            }
            try {
                return LocalDate.parse(valor.trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("fecha de nacimiento inválida (formato aaaa-mm-dd): " + valor.trim());
            }
        }

        private static boolean booleano(String valor) {
            return switch (valor.trim().toUpperCase()) {
                case "TRUE" -> true;
                case "FALSE" -> false;
                default -> throw new IllegalArgumentException("Eliminado debe ser True o False: " + valor.trim());
            };
        }
    }
}
