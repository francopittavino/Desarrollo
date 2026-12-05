package com.deso.capitalhumano.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Reloj del sistema como bean: los servicios obtienen la fecha y hora con
 * {@code LocalDateTime.now(clock)}, y en los tests se reemplaza por un reloj fijo.
 */
@Configuration
public class RelojConfig {

    @Bean
    public Clock reloj() {
        return Clock.systemDefaultZone();
    }
}
