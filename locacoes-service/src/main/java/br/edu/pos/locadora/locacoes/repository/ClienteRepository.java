package br.edu.pos.locadora.locacoes.repository;

import br.edu.pos.locadora.locacoes.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByCpf(String cpf);
    boolean existsByCpfAndIdNot(String cpf, Long id);
    boolean existsByCnh(String cnh);
    boolean existsByCnhAndIdNot(String cnh, Long id);
}
