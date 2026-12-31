package br.edu.pos.locadora.locacoes.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

/** /actuator/circuitbreakers: estado e metricas de cada circuit breaker. */
@Component
@Endpoint(id = "circuitbreakers")
public class CircuitBreakersEndpoint {
    private final CircuitBreakerRegistry registry;

    public CircuitBreakersEndpoint(CircuitBreakerRegistry registry) { this.registry = registry; }

    @ReadOperation
    public Map<String, Object> circuitBreakers() {
        Map<String, Object> resultado = new LinkedHashMap<>();
        for (CircuitBreaker cb : registry.getAllCircuitBreakers()) {
            CircuitBreaker.Metrics m = cb.getMetrics();
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("estado", cb.getState().name());
            info.put("taxaFalhas", m.getFailureRate());
            info.put("chamadasNaJanela", m.getNumberOfBufferedCalls());
            info.put("chamadasComFalha", m.getNumberOfFailedCalls());
            info.put("chamadasComSucesso", m.getNumberOfSuccessfulCalls());
            info.put("chamadasNegadas", m.getNumberOfNotPermittedCalls());
            info.put("limiarFalhas", cb.getCircuitBreakerConfig().getFailureRateThreshold());
            resultado.put(cb.getName(), info);
        }
        return resultado;
    }
}
