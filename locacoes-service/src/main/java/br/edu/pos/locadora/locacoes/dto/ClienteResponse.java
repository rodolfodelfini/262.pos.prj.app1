package br.edu.pos.locadora.locacoes.dto;

import br.edu.pos.locadora.locacoes.model.Cliente;
import java.time.LocalDate;

public record ClienteResponse(Long id, String nome, String cpf, String email, String telefone, String cnh, LocalDate validadeCnh) {
    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNome(), c.getCpf(), c.getEmail(), c.getTelefone(), c.getCnh(), c.getValidadeCnh());
    }
}
