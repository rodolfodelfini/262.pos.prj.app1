package br.edu.pos.locadora.locacoes.client;

import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Unico ponto de acesso ao frota-service. */
@Component
public class FrotaClient {

    private final RestClient restClient;

    public FrotaClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://frota-service").build();
    }

    public Map<String, Object> consultarInstancia() {
        return restClient.get()
                .uri("/veiculos/instancia")
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { });
    }
}
