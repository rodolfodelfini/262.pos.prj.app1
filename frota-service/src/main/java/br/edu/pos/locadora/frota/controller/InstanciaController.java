package br.edu.pos.locadora.frota.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Provisorio (etapa 1): mostra qual instancia respondeu. Depois use o cabecalho X-Instance-Port. */
@RestController
@RequestMapping("/veiculos/instancia")
public class InstanciaController {

    private final String servico;
    private final int porta;

    public InstanciaController(@Value("${spring.application.name}") String servico,
                               @Value("${server.port}") int porta) {
        this.servico = servico;
        this.porta = porta;
    }

    @GetMapping
    public Map<String, Object> instancia() {
        return Map.of("servico", servico, "porta", porta);
    }
}
