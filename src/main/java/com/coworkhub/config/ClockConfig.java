package com.coworkhub.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // Reloj unico de la aplicacion: en las pruebas se puede reemplazar por uno fijo
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
