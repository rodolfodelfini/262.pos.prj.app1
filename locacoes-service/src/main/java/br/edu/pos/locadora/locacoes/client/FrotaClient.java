package br.edu.pos.locadora.locacoes.client;

import br.edu.pos.locadora.locacoes.dto.VeiculoFrota;
import br.edu.pos.locadora.locacoes.exception.FrotaIndisponivelException;
import br.edu.pos.locadora.locacoes.exception.RecursoNaoEncontradoException;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** Unico ponto de acesso ao frota-service. */
@Component
public class FrotaClient {

    private final RestClient restClient;

    public FrotaClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://frota-service").build();
    }

    public Map<String, Object> consultarInstancia() {
        return executar(() -> restClient.get().uri("/veiculos/instancia").retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { }));
    }

    public VeiculoFrota buscarVeiculo(Long id) {
        return executar(() -> restClient.get().uri("/veiculos/{id}", id).retrieve().body(VeiculoFrota.class));
    }

    public void alterarStatus(Long id, String status) {
        executar(() -> restClient.patch().uri("/veiculos/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("status", status)).retrieve().toBodilessEntity());
    }

    private <T> T executar(Supplier<T> chamada) {
        try {
            return chamada.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNaoEncontradoException("Veiculo nao encontrado no frota-service.");
        } catch (HttpClientErrorException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new FrotaIndisponivelException("frota-service indisponivel: " + e.getClass().getSimpleName(), e);
        }
    }
}
