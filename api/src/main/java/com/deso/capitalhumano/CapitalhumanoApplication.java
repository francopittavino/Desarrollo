package com.deso.capitalhumano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API de Capital Humano (Spring Boot).
 * <p>
 * Al iniciar, Spring crea la base con {@code schema.sql} y carga el seed de {@code data.sql}.
 * </p>
 */
@SpringBootApplication
public class CapitalhumanoApplication {

	/**
	 * Inicia la aplicación.
	 *
	 * @param args argumentos de línea de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(CapitalhumanoApplication.class, args);
	}

}
