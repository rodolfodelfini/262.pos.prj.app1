package br.edu.pos.locadora.frota.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "categorias")
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60, unique = true)
    private String nome;
    @Column(length = 255)
    private String descricao;
    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;
    @Column(name = "percentual_multa_atraso", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualMultaAtraso;

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(BigDecimal valorDiaria) { this.valorDiaria = valorDiaria; }
    public BigDecimal getPercentualMultaAtraso() { return percentualMultaAtraso; }
    public void setPercentualMultaAtraso(BigDecimal p) { this.percentualMultaAtraso = p; }
}
