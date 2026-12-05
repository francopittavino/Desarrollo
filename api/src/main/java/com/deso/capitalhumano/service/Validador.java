package com.deso.capitalhumano.service;

import com.deso.capitalhumano.exception.ValidacionException;

import java.util.ArrayList;
import java.util.List;

/**
 * Acumula los errores de validación de un formulario para informarlos TODOS juntos
 * (flujo alternativo 2.A de los CU de alta y modificación).
 */
public class Validador {

    private final List<String> faltantes = new ArrayList<>();
    private final List<String> largos = new ArrayList<>();
    private final List<String> otros = new ArrayList<>();

    /** Requerimiento especial de los CU: los datos literales se ingresan SIEMPRE en mayúsculas. */
    public static String mayusculas(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    /** Igual que {@link #mayusculas(String)} pero devuelve null si queda vacío (campos opcionales). */
    public static String mayusculasOpcional(String valor) {
        String v = mayusculas(valor);
        return v.isEmpty() ? null : v;
    }

    public Validador obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            faltantes.add(campo);
        }
        return this;
    }

    public Validador obligatorio(Object valor, String campo) {
        if (valor == null) {
            faltantes.add(campo);
        }
        return this;
    }

    public Validador largoMaximo(String valor, int maximo, String campo) {
        if (valor != null && valor.length() > maximo) {
            largos.add(campo + " (máx. " + maximo + " caracteres)");
        }
        return this;
    }

    public Validador error(boolean condicion, String mensaje) {
        if (condicion) {
            otros.add(mensaje);
        }
        return this;
    }

    public boolean faltaAlguno(String... campos) {
        return List.of(campos).stream().anyMatch(faltantes::contains);
    }

    public List<String> getErrores() {
        List<String> errores = new ArrayList<>();
        if (!faltantes.isEmpty()) {
            errores.add("Los siguientes campos son obligatorios: " + String.join(", ", faltantes));
        }
        if (!largos.isEmpty()) {
            errores.add("Los siguientes campos exceden la longitud máxima: " + String.join(", ", largos));
        }
        errores.addAll(otros);
        return errores;
    }

    public void validar() {
        List<String> errores = getErrores();
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
