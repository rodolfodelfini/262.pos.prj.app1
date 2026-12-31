package br.edu.pos.locadora.locacoes.controller;

import br.edu.pos.locadora.locacoes.dto.ClienteRequest;
import br.edu.pos.locadora.locacoes.dto.ClienteResponse;
import br.edu.pos.locadora.locacoes.service.ClienteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteService service;

    public ClienteController(ClienteService service) { this.service = service; }

    @GetMapping
    public List<ClienteResponse> listar() { return service.listar().stream().map(ClienteResponse::de).toList(); }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) { return ClienteResponse.de(service.buscar(id)); }

    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@Valid @RequestBody ClienteRequest r) {
        var c = ClienteResponse.de(service.criar(r));
        return ResponseEntity.created(URI.create("/clientes/" + c.id())).body(c);
    }

    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest r) {
        return ClienteResponse.de(service.atualizar(id, r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
