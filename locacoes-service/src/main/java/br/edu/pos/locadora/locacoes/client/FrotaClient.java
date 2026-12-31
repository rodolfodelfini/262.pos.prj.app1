package br.edu.pos.locadora.locacoes.client;

import br.edu.pos.locadora.locacoes.dto.VeiculoFrota;
import br.edu.pos.locadora.locacoes.exception.FrotaIndisponivelException;
import br.edu.pos.locadora.locacoes.exception.RecursoNaoEncontradoException;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import java.util.Map;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Unico ponto de acesso ao frota-service.
 * Leitura: Retry -> CircuitBreaker -> Bulkhead -> HTTP. Escrita: CircuitBreaker -> Bulkhead -> HTTP (sem retry).
 * Fallback: qualquer falha que nao seja 4xx vira FrotaIndisponivelException (503), negando a operacao.
 */
@Component
public class FrotaClient {
    private static final Logger log = LoggerFactory.getLogger(FrotaClient.class);

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retryLeitura;
    private final Bulkhead bulkhead;

    public FrotaClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
                       CircuitBreaker frotaCircuitBreaker, Retry frotaRetryLeitura, Bulkhead frotaBulkhead) {
        this.restClient = builder.baseUrl("http://frota-service").build();
        this.circuitBreaker = frotaCircuitBreaker;
        this.retryLeitura = frotaRetryLeitura;
        this.bulkhead = frotaBulkhead;
    }

    public Map<String, Object> consultarInstancia() {
        return leitura(() -> restClient.get().uri("/veiculos/instancia").retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { }));
    }

    public VeiculoFrota buscarVeiculo(Long id) {
        return leitura(() -> restClient.get().uri("/veiculos/{id}", id).retrieve().body(VeiculoFrota.class));
    }

    public void alterarStatus(Long id, String status) {
        escrita(() -> restClient.patch().uri("/veiculos/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("status", status)).retrieve().toBodilessEntity());
    }

    private <T> T leitura(Supplier<T> chamada) {
        Supplier<T> protegida = Retry.decorateSupplier(retryLeitura,
                CircuitBreaker.decorateSupplier(circuitBreaker, Bulkhead.decorateSupplier(bulkhead, chamada)));
        return executar(protegida);
    }

    private <T> T escrita(Supplier<T> chamada) {
        return executar(CircuitBreaker.decorateSupplier(circuitBreaker, Bulkhead.decorateSupplier(bulkhead, chamada)));
    }

    private <T> T executar(Supplier<T> chamada) {
        try {
            return chamada.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNaoEncontradoException("Veiculo nao encontrado no frota-service.");
        } catch (HttpClientErrorException e) {
            throw e;
        } catch (RuntimeException e) {
            // Fallback: nega a operacao com 503 em vez de propagar timeout/500
            log.warn("Fallback frota ({}): {} - circuito {}", e.getClass().getSimpleName(), e.getMessage(), circuitBreaker.getState());
            throw new FrotaIndisponivelException(
                    "frota-service indisponivel (" + e.getClass().getSimpleName() + ", circuito " + circuitBreaker.getState()
                            + "). Tente novamente em instantes.", e);
        }
    }
}
