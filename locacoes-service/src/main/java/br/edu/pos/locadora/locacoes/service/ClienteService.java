package br.edu.pos.locadora.locacoes.service;

import br.edu.pos.locadora.locacoes.dto.ClienteRequest;
import br.edu.pos.locadora.locacoes.exception.ConflitoException;
import br.edu.pos.locadora.locacoes.exception.RecursoNaoEncontradoException;
import br.edu.pos.locadora.locacoes.model.Cliente;
import br.edu.pos.locadora.locacoes.repository.ClienteRepository;
import br.edu.pos.locadora.locacoes.repository.LocacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {
    private final ClienteRepository clientes;
    private final LocacaoRepository locacoes;

    public ClienteService(ClienteRepository clientes, LocacaoRepository locacoes) {
        this.clientes = clientes;
        this.locacoes = locacoes;
    }

    public List<Cliente> listar() { return clientes.findAll(); }

    public Cliente buscar(Long id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + id + " nao encontrado."));
    }

    @Transactional
    public Cliente criar(ClienteRequest r) {
        if (clientes.existsByCpf(r.cpf())) throw new ConflitoException("CPF ja cadastrado.");
        if (clientes.existsByCnh(r.cnh())) throw new ConflitoException("CNH ja cadastrada.");
        Cliente c = new Cliente();
        aplicar(c, r);
        return clientes.save(c);
    }

    @Transactional
    public Cliente atualizar(Long id, ClienteRequest r) {
        Cliente c = buscar(id);
        if (clientes.existsByCpfAndIdNot(r.cpf(), id)) throw new ConflitoException("CPF ja cadastrado.");
        if (clientes.existsByCnhAndIdNot(r.cnh(), id)) throw new ConflitoException("CNH ja cadastrada.");
        aplicar(c, r);
        return clientes.save(c);
    }

    @Transactional
    public void excluir(Long id) {
        Cliente c = buscar(id);
        if (locacoes.existsByClienteId(id)) throw new ConflitoException("Cliente " + id + " possui locacoes e nao pode ser excluido.");
        clientes.delete(c);
    }

    private void aplicar(Cliente c, ClienteRequest r) {
        c.setNome(r.nome().trim());
        c.setCpf(r.cpf());
        c.setEmail(r.email());
        c.setTelefone(r.telefone());
        c.setCnh(r.cnh());
        c.setValidadeCnh(r.validadeCnh());
    }
}
