package br.edu.pos.locadora.locacoes.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String nome;
    @Column(nullable = false, length = 11, unique = true)
    private String cpf;
    @Column(nullable = false, length = 120)
    private String email;
    @Column(length = 20)
    private String telefone;
    @Column(nullable = false, length = 11, unique = true)
    private String cnh;
    @Column(name = "validade_cnh", nullable = false)
    private LocalDate validadeCnh;

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCnh() { return cnh; }
    public void setCnh(String cnh) { this.cnh = cnh; }
    public LocalDate getValidadeCnh() { return validadeCnh; }
    public void setValidadeCnh(LocalDate v) { this.validadeCnh = v; }
}
