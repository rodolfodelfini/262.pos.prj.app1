package br.edu.pos.locadora.frota.repository;

import br.edu.pos.locadora.frota.model.StatusVeiculo;
import br.edu.pos.locadora.frota.model.Veiculo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    List<Veiculo> findByStatus(StatusVeiculo status);
    boolean existsByPlaca(String placa);
    boolean existsByPlacaAndIdNot(String placa, Long id);
    boolean existsByCategoriaId(Long categoriaId);
}
