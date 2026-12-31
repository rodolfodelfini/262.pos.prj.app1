package br.edu.pos.locadora.frota.service;

import br.edu.pos.locadora.frota.dto.CategoriaRequest;
import br.edu.pos.locadora.frota.exception.ConflitoException;
import br.edu.pos.locadora.frota.exception.RecursoNaoEncontradoException;
import br.edu.pos.locadora.frota.model.Categoria;
import br.edu.pos.locadora.frota.repository.CategoriaRepository;
import br.edu.pos.locadora.frota.repository.VeiculoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final VeiculoRepository veiculos;

    public CategoriaService(CategoriaRepository categorias, VeiculoRepository veiculos) {
        this.categorias = categorias;
        this.veiculos = veiculos;
    }

    public List<Categoria> listar() { return categorias.findAll(); }

    public Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Categoria " + id + " nao encontrada."));
    }

    @Transactional
    public Categoria criar(CategoriaRequest r) {
        if (categorias.existsByNomeIgnoreCase(r.nome())) throw new ConflitoException("Ja existe categoria com o nome " + r.nome() + ".");
        Categoria c = new Categoria();
        aplicar(c, r);
        return categorias.save(c);
    }

    @Transactional
    public Categoria atualizar(Long id, CategoriaRequest r) {
        Categoria c = buscar(id);
        if (categorias.existsByNomeIgnoreCaseAndIdNot(r.nome(), id)) throw new ConflitoException("Ja existe categoria com o nome " + r.nome() + ".");
        aplicar(c, r);
        return categorias.save(c);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria c = buscar(id);
        if (veiculos.existsByCategoriaId(id)) throw new ConflitoException("Categoria " + id + " possui veiculos e nao pode ser excluida.");
        categorias.delete(c);
    }

    private void aplicar(Categoria c, CategoriaRequest r) {
        c.setNome(r.nome().trim());
        c.setDescricao(r.descricao());
        c.setValorDiaria(r.valorDiaria());
        c.setPercentualMultaAtraso(r.percentualMultaAtraso());
    }
}
