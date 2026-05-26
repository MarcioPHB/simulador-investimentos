package com.caixaverso.service;

import com.caixaverso.model.CalculationStep;
import com.caixaverso.model.Simulation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Camada de negocio: calculo de juros compostos e persistencia.
 * Nenhuma regra de negocio fica no Resource.
 */
@ApplicationScoped
public class SimulationService {

    private static final MathContext MC    = new MathContext(20, RoundingMode.HALF_UP);
    private static final BigDecimal  CEM   = BigDecimal.valueOf(100);
    private static final int         SCALE = 2;
    private static final RoundingMode MODO = RoundingMode.HALF_UP;

    /**
     * Calcula juros compostos mes a mes, persiste e retorna a simulacao.
     *
     * Estrategia de persistencia:
     *   1. Calcular tudo em memoria
     *   2. Montar a entidade completa (sem campos nulos)
     *   3. Persistir UMA unica vez — cascade ALL propaga para os steps
     *
     * @param valorInicial    principal
     * @param taxaJurosMensal taxa em % (ex: 1.5 = 1,5% a.m.)
     * @param prazoMeses      numero de periodos
     * @return Simulation persistida com ID e memoria de calculo
     */
    @Transactional
    public Simulation simulate(BigDecimal valorInicial, BigDecimal taxaJurosMensal, int prazoMeses) {

        // ── 1. Calcular tudo em memoria ──────────────────────────────────────
        BigDecimal saldo      = valorInicial;
        BigDecimal totalJuros = BigDecimal.ZERO;
        List<CalculationStep> steps = new ArrayList<>();

        for (int mes = 1; mes <= prazoMeses; mes++) {
            BigDecimal juros      = saldo.multiply(taxaJurosMensal, MC).divide(CEM, 10, MODO);
            BigDecimal saldoFinal = saldo.add(juros, MC);

            CalculationStep step = new CalculationStep();
            step.setMes(mes);
            step.setSaldoInicial(saldo.setScale(SCALE, MODO));
            step.setJuros(juros.setScale(SCALE, MODO));
            step.setSaldoFinal(saldoFinal.setScale(SCALE, MODO));

            steps.add(step);
            saldo      = saldoFinal;
            totalJuros = totalJuros.add(juros, MC);
        }

        // ── 2. Montar entidade completa (nenhum campo obrigatorio nulo) ──────
        Simulation sim = new Simulation();
        sim.setValorInicial(valorInicial.setScale(SCALE, MODO));
        sim.setTaxaJurosMensal(taxaJurosMensal);
        sim.setPrazoMeses(prazoMeses);
        sim.setValorTotalFinal(saldo.setScale(SCALE, MODO));
        sim.setValorTotalJuros(totalJuros.setScale(SCALE, MODO));

        // Associa os steps a esta simulacao
        steps.forEach(step -> step.setSimulation(sim));
        sim.setSteps(steps);

        // ── 3. Persistir uma unica vez — cascade ALL persiste os steps ───────
        sim.persist();

        return sim;
    }

    /**
     * Busca simulacao pelo UUID.
     *
     * @param id UUID da simulacao
     * @return Simulation ou null se nao encontrada
     */
    public Simulation findById(UUID id) {
        return Simulation.findById(id);
    }
}
