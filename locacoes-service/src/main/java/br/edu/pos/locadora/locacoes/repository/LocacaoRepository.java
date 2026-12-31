package br.edu.pos.locadora.locacoes.repository;

import br.edu.pos.locadora.locacoes.model.Locacao;
import br.edu.pos.locadora.locacoes.model.StatusLocacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocacaoRepository extends JpaRepository<Locacao, Long> {
    List<Locacao> findByStatus(StatusLocacao status);
    List<Locacao> findByClienteId(Long clienteId);
    boolean existsByClienteId(Long clienteId);
}
