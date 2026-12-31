package br.edu.pos.locadora.locacoes.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "locacoes")
public class Locacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    /** Referencia externa ao frota-service, sem FK. */
    @Column(name = "veiculo_id", nullable = false)
    private Long veiculoId;
    @Column(name = "veiculo_placa", nullable = false, length = 7)
    private String veiculoPlaca;
    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;
    @Column(name = "percentual_multa_atraso", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualMultaAtraso;
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;
    @Column(name = "data_fim_prevista", nullable = false)
    private LocalDate dataFimPrevista;
    @Column(name = "data_retirada")
    private LocalDate dataRetirada;
    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatusLocacao status = StatusLocacao.RESERVADA;
    @Column(name = "valor_diarias", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiarias;
    @Column(name = "valor_multa", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMulta = BigDecimal.ZERO;
    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Long getVeiculoId() { return veiculoId; }
    public void setVeiculoId(Long veiculoId) { this.veiculoId = veiculoId; }
    public String getVeiculoPlaca() { return veiculoPlaca; }
    public void setVeiculoPlaca(String p) { this.veiculoPlaca = p; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(BigDecimal v) { this.valorDiaria = v; }
    public BigDecimal getPercentualMultaAtraso() { return percentualMultaAtraso; }
    public void setPercentualMultaAtraso(BigDecimal p) { this.percentualMultaAtraso = p; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate d) { this.dataInicio = d; }
    public LocalDate getDataFimPrevista() { return dataFimPrevista; }
    public void setDataFimPrevista(LocalDate d) { this.dataFimPrevista = d; }
    public LocalDate getDataRetirada() { return dataRetirada; }
    public void setDataRetirada(LocalDate d) { this.dataRetirada = d; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDate d) { this.dataDevolucao = d; }
    public StatusLocacao getStatus() { return status; }
    public void setStatus(StatusLocacao s) { this.status = s; }
    public BigDecimal getValorDiarias() { return valorDiarias; }
    public void setValorDiarias(BigDecimal v) { this.valorDiarias = v; }
    public BigDecimal getValorMulta() { return valorMulta; }
    public void setValorMulta(BigDecimal v) { this.valorMulta = v; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal v) { this.valorTotal = v; }
}
