package br.edu.pos.locadora.frota.controller;

import br.edu.pos.locadora.frota.dto.CategoriaRequest;
import br.edu.pos.locadora.frota.dto.CategoriaResponse;
import br.edu.pos.locadora.frota.service.CategoriaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService service;

    public CategoriaController(CategoriaService service) { this.service = service; }

    @GetMapping
    public List<CategoriaResponse> listar() { return service.listar().stream().map(CategoriaResponse::de).toList(); }

    @GetMapping("/{id}")
    public CategoriaResponse buscar(@PathVariable Long id) { return CategoriaResponse.de(service.buscar(id)); }

    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest r) {
        var c = CategoriaResponse.de(service.criar(r));
        return ResponseEntity.created(URI.create("/categorias/" + c.id())).body(c);
    }

    @PutMapping("/{id}")
    public CategoriaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest r) {
        return CategoriaResponse.de(service.atualizar(id, r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
