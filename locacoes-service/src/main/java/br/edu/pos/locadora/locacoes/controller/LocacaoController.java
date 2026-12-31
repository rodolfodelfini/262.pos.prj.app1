package br.edu.pos.locadora.locacoes.controller;

import br.edu.pos.locadora.locacoes.dto.DataRequest;
import br.edu.pos.locadora.locacoes.dto.LocacaoResponse;
import br.edu.pos.locadora.locacoes.dto.ReservaRequest;
import br.edu.pos.locadora.locacoes.model.StatusLocacao;
import br.edu.pos.locadora.locacoes.service.LocacaoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/locacoes")
public class LocacaoController {
    private final LocacaoService service;

    public LocacaoController(LocacaoService service) { this.service = service; }

    @GetMapping
    public List<LocacaoResponse> listar(@RequestParam(required = false) StatusLocacao status,
                                        @RequestParam(required = false) Long clienteId) {
        return service.listar(status, clienteId).stream().map(LocacaoResponse::de).toList();
    }

    @GetMapping("/{id:\\d+}")
    public LocacaoResponse buscar(@PathVariable Long id) { return LocacaoResponse.de(service.buscar(id)); }

    /** Reserva: valida cliente, CNH e disponibilidade do veiculo no frota-service. */
    @PostMapping
    public ResponseEntity<LocacaoResponse> reservar(@Valid @RequestBody ReservaRequest r) {
        var l = LocacaoResponse.de(service.reservar(r));
        return ResponseEntity.created(URI.create("/locacoes/" + l.id())).body(l);
    }

    @PostMapping("/{id:\\d+}/retirada")
    public LocacaoResponse retirar(@PathVariable Long id, @RequestBody(required = false) DataRequest r) {
        return LocacaoResponse.de(service.retirar(id, r == null ? null : r.data()));
    }

    @PostMapping("/{id:\\d+}/devolucao")
    public LocacaoResponse devolver(@PathVariable Long id, @RequestBody(required = false) DataRequest r) {
        return LocacaoResponse.de(service.devolver(id, r == null ? null : r.data()));
    }

    @PostMapping("/{id:\\d+}/cancelamento")
    public LocacaoResponse cancelar(@PathVariable Long id) { return LocacaoResponse.de(service.cancelar(id)); }
}
