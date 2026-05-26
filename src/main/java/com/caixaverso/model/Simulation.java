package com.caixaverso.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "simulation")
public class Simulation extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorInicial;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal taxaJurosMensal;

    @Column(nullable = false)
    private int prazoMeses;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorTotalFinal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorTotalJuros;

    @JsonManagedReference
    @OneToMany(mappedBy = "simulation", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @OrderBy("mes ASC")
    private List<CalculationStep> steps = new ArrayList<>();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public BigDecimal getValorInicial() { return valorInicial; }
    public void setValorInicial(BigDecimal valorInicial) { this.valorInicial = valorInicial; }

    public BigDecimal getTaxaJurosMensal() { return taxaJurosMensal; }
    public void setTaxaJurosMensal(BigDecimal taxaJurosMensal) { this.taxaJurosMensal = taxaJurosMensal; }

    public int getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(int prazoMeses) { this.prazoMeses = prazoMeses; }

    public BigDecimal getValorTotalFinal() { return valorTotalFinal; }
    public void setValorTotalFinal(BigDecimal valorTotalFinal) { this.valorTotalFinal = valorTotalFinal; }

    public BigDecimal getValorTotalJuros() { return valorTotalJuros; }
    public void setValorTotalJuros(BigDecimal valorTotalJuros) { this.valorTotalJuros = valorTotalJuros; }

    public List<CalculationStep> getSteps() { return steps; }
    public void setSteps(List<CalculationStep> steps) { this.steps = steps; }
}
