package com.example.observability.config;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the OpenTelemetry {@link Tracer} and {@link Meter} beans backed by
 * {@link GlobalOpenTelemetry}. When the application runs with {@code -javaagent},
 * the OpenTelemetry Java Agent bridges {@link GlobalOpenTelemetry} to its SDK and
 * propagates the active HTTP span context.
 */
@Configuration
public class OpenTelemetryConfig {

    @Bean
    public Tracer tracer() {
        return GlobalOpenTelemetry.getTracer("com.example.observability");
    }

    @Bean
    public Meter meter() {
        return GlobalOpenTelemetry.getMeter("com.example.observability");
    }
}
