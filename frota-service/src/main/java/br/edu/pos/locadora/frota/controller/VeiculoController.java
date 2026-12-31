package br.edu.pos.locadora.frota.controller;

import br.edu.pos.locadora.frota.dto.StatusRequest;
import br.edu.pos.locadora.frota.dto.VeiculoRequest;
import br.edu.pos.locadora.frota.dto.VeiculoResponse;
import br.edu.pos.locadora.frota.model.StatusVeiculo;
import br.edu.pos.locadora.frota.service.VeiculoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {
    private final VeiculoService service;

    public VeiculoController(VeiculoService service) { this.service = service; }

    @GetMapping
    public List<VeiculoResponse> listar(@RequestParam(required = false) StatusVeiculo status) {
        return service.listar(status).stream().map(VeiculoResponse::de).toList();
    }

    @GetMapping("/{id:\\d+}")
    public VeiculoResponse buscar(@PathVariable Long id) { return VeiculoResponse.de(service.buscar(id)); }

    @PostMapping
    public ResponseEntity<VeiculoResponse> criar(@Valid @RequestBody VeiculoRequest r) {
        var v = VeiculoResponse.de(service.criar(r));
        return ResponseEntity.created(URI.create("/veiculos/" + v.id())).body(v);
    }

    @PutMapping("/{id:\\d+}")
    public VeiculoResponse atualizar(@PathVariable Long id, @Valid @RequestBody VeiculoRequest r) {
        return VeiculoResponse.de(service.atualizar(id, r));
    }

    /** Usado pelo locacoes-service (reserva, retirada, devolucao, cancelamento) e pela manutencao. */
    @PatchMapping("/{id:\\d+}/status")
    public VeiculoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return VeiculoResponse.de(service.alterarStatus(id, r.status()));
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
