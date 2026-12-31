package br.edu.pos.locadora.locacoes.controller;

import br.edu.pos.locadora.locacoes.client.FrotaClient;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Provisorio (etapa 1): mostra qual instancia da frota atendeu a chamada B -> A. */
@RestController
@RequestMapping("/locacoes/diagnostico")
public class DiagnosticoController {

    private final FrotaClient frotaClient;

    public DiagnosticoController(FrotaClient frotaClient) {
        this.frotaClient = frotaClient;
    }

    @GetMapping("/frota")
    public Map<String, Object> frota() {
        return frotaClient.consultarInstancia();
    }
}
