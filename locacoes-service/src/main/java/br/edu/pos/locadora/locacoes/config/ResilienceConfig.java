package br.edu.pos.locadora.locacoes.config;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.micrometer.tagged.TaggedCircuitBreakerMetrics;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

/**
 * Resilience4j na chamada locacoes -> frota, configurado por codigo (API da biblioteca),
 * sem o starter de Spring Boot. Valores pequenos para o experimento de caos ser visivel.
 */
@Configuration
public class ResilienceConfig {

    public static final String FROTA = "frota";

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry(MeterRegistry meterRegistry) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(6)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .permittedNumberOfCallsInHalfOpenState(2)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                // 4xx (ex.: 404 veiculo inexistente) e resposta valida do servico, nao falha
                .ignoreExceptions(HttpClientErrorException.class)
                .build();
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        registry.circuitBreaker(FROTA);
        // Metricas resilience4j_circuitbreaker_* em /actuator/metrics
        TaggedCircuitBreakerMetrics.ofCircuitBreakerRegistry(registry).bindTo(meterRegistry);
        return registry;
    }

    @Bean
    public CircuitBreaker frotaCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker(FROTA);
    }

    /** Retry somente em leituras (GET): repetir PATCH poderia duplicar efeito. */
    @Bean
    public Retry frotaRetryLeitura() {
        return Retry.of(FROTA + "-leitura", RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(300))
                .retryExceptions(ResourceAccessException.class, HttpServerErrorException.class, IllegalStateException.class)
                .ignoreExceptions(HttpClientErrorException.class)
                .build());
    }

    /** Limita chamadas simultaneas a frota, para nao esgotar o locacoes-service se ela ficar lenta. */
    @Bean
    public Bulkhead frotaBulkhead() {
        return Bulkhead.of(FROTA, BulkheadConfig.custom()
                .maxConcurrentCalls(10)
                .maxWaitDuration(Duration.ofMillis(200))
                .build());
    }
}
