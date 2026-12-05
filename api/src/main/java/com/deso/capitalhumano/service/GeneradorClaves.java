package com.deso.capitalhumano.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * CU025 requerimiento especial: "Las claves de ingreso se generarán aleatoriamente y deberán
 * contener letras y dígitos. Además serán de longitud de 8 caracteres".
 * Se omiten los caracteres que se confunden fácilmente (I, O, 0, 1).
 */
@Component
public class GeneradorClaves {

    public static final int LARGO = 8;
    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String DIGITOS = "23456789";
    private static final String TODOS = LETRAS + DIGITOS;
    private static final Pattern FORMATO = Pattern.compile("^(?=.*[A-Z])(?=.*[0-9])[A-Z0-9]{" + LARGO + "}$");

    private final SecureRandom random = new SecureRandom();

    /** Garantiza al menos una letra y un dígito, en posiciones al azar. */
    public String generar() {
        char[] clave = new char[LARGO];
        clave[0] = LETRAS.charAt(random.nextInt(LETRAS.length()));
        clave[1] = DIGITOS.charAt(random.nextInt(DIGITOS.length()));
        for (int i = 2; i < LARGO; i++) {
            clave[i] = TODOS.charAt(random.nextInt(TODOS.length()));
        }
        for (int i = LARGO - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char aux = clave[i];
            clave[i] = clave[j];
            clave[j] = aux;
        }
        return new String(clave);
    }

    public static boolean esValida(String clave) {
        return clave != null && FORMATO.matcher(clave).matches();
    }
}
