package cl.duoc.mastermartini.usuarios.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj del sistema como bean: las pruebas lo reemplazan por uno fijo para simular códigos expirados.
 */
@Configuration
public class RelojConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
