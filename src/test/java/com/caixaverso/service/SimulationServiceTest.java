package com.caixaverso.service;

import com.caixaverso.model.CalculationStep;
import com.caixaverso.model.Simulation;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@DisplayName("SimulationService — Testes de Unidade e Servico")
class SimulationServiceTest {

    @Inject
    SimulationService service;

    // ── Cenario feliz ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Deve calcular e persistir simulacao com 12 meses")
    void deveCalcularEPersistir12Meses() {
        Simulation sim = service.simulate(
                new BigDecimal("1000.00"),
                new BigDecimal("1.5"),
                12
        );
        assertNotNull(sim);
        assertNotNull(sim.getId(), "ID deve ser gerado apos persistencia");
        assertNotNull(sim.getValorTotalFinal());
        assertNotNull(sim.getValorTotalJuros());
        assertEquals(12, sim.getSteps().size());
    }

    @Test
    @DisplayName("Juros do 1o mes: 1000 * 1.5% = 15.00")
    void deveCalcularJurosPrimeiroMesCorretamente() {
        Simulation sim = service.simulate(
                new BigDecimal("1000.00"),
                new BigDecimal("1.5"),
                12
        );
        CalculationStep mes1 = sim.getSteps().get(0);
        assertEquals(1, mes1.getMes());
        assertEquals(new BigDecimal("1000.00"), mes1.getSaldoInicial());
        assertEquals(new BigDecimal("15.00"),   mes1.getJuros());
        assertEquals(new BigDecimal("1015.00"), mes1.getSaldoFinal());
    }

    @Test
    @DisplayName("Juros compostos: saldo do mes 2 usa saldo final do mes 1")
    void deveAplicarJurosCompostosNoSegundoMes() {
        Simulation sim = service.simulate(
                new BigDecimal("1000.00"),
                new BigDecimal("1.5"),
                12
        );
        CalculationStep mes2 = sim.getSteps().get(1);
        // saldoInicial mes 2 = saldoFinal mes 1 = 1015.00
        assertEquals(new BigDecimal("1015.00"), mes2.getSaldoInicial());
        // 1015.00 * 1.5 / 100 = 15.225 → 15.23
        assertEquals(new BigDecimal("15.23"), mes2.getJuros());
        assertEquals(new BigDecimal("1030.23"), mes2.getSaldoFinal());
    }

    @Test
    @DisplayName("valorTotalFinal deve ser maior que valorInicial")
    void valorTotalFinalDeveSerMaiorQueInicial() {
        Simulation sim = service.simulate(
                new BigDecimal("5000.00"),
                new BigDecimal("2.0"),
                24
        );
        assertTrue(sim.getValorTotalFinal().compareTo(new BigDecimal("5000.00")) > 0);
    }

    // ── Prazo minimo (1 mes) ──────────────────────────────────────────────────

    @Test
    @DisplayName("Prazo de 1 mes deve gerar exatamente 1 step")
    void simulacaoUmMes() {
        Simulation sim = service.simulate(
                new BigDecimal("2000.00"),
                new BigDecimal("3.0"),
                1
        );
        assertEquals(1, sim.getSteps().size());
        CalculationStep step = sim.getSteps().get(0);
        assertEquals(new BigDecimal("60.00"),   step.getJuros());
        assertEquals(new BigDecimal("2060.00"), step.getSaldoFinal());
        assertEquals(new BigDecimal("2060.00"), sim.getValorTotalFinal());
        assertEquals(new BigDecimal("60.00"),   sim.getValorTotalJuros());
    }

    // ── Taxa pequena ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Taxa minima de 0.01%: juros mes 1 = 1.00 para principal 10000")
    void deveCalcularComTaxaPequena() {
        Simulation sim = service.simulate(
                new BigDecimal("10000.00"),
                new BigDecimal("0.01"),
                6
        );
        assertNotNull(sim);
        assertEquals(6, sim.getSteps().size());
        assertEquals(new BigDecimal("1.00"), sim.getSteps().get(0).getJuros());
    }

    // ── Valor alto ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Principal alto 1.000.000: juros mes 1 = 10.000")
    void deveCalcularComValorAlto() {
        Simulation sim = service.simulate(
                new BigDecimal("1000000.00"),
                new BigDecimal("1.0"),
                3
        );
        assertNotNull(sim);
        assertEquals(3, sim.getSteps().size());
        assertEquals(new BigDecimal("10000.00"), sim.getSteps().get(0).getJuros());
    }

    // ── Progressao dos meses ──────────────────────────────────────────────────

    @Test
    @DisplayName("Numeros dos meses devem ser sequenciais de 1 a N")
    void mesesDevemSerSequenciais() {
        int prazo = 6;
        Simulation sim = service.simulate(
                new BigDecimal("1000.00"),
                new BigDecimal("1.0"),
                prazo
        );
        for (int i = 0; i < prazo; i++) {
            assertEquals(i + 1, sim.getSteps().get(i).getMes());
        }
    }

    @Test
    @DisplayName("SaldoInicial de cada mes deve ser SaldoFinal do mes anterior")
    void saldoInicialDeveSerSaldoFinalAnterior() {
        Simulation sim = service.simulate(
                new BigDecimal("1000.00"),
                new BigDecimal("2.0"),
                5
        );
        for (int i = 1; i < sim.getSteps().size(); i++) {
            BigDecimal saldoFinalAnterior = sim.getSteps().get(i - 1).getSaldoFinal();
            BigDecimal saldoInicialAtual  = sim.getSteps().get(i).getSaldoInicial();
            assertEquals(saldoFinalAnterior, saldoInicialAtual,
                "Mes " + (i + 1) + ": saldoInicial deve ser saldoFinal do mes anterior");
        }
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById deve retornar simulacao persistida")
    void findByIdDeveRetornarSimulacaoPersistida() {
        Simulation criada = service.simulate(
                new BigDecimal("3000.00"),
                new BigDecimal("1.0"),
                6
        );
        Simulation encontrada = service.findById(criada.getId());
        assertNotNull(encontrada);
        assertEquals(criada.getId(), encontrada.getId());
        assertEquals(6, encontrada.getSteps().size());
    }

    @Test
    @DisplayName("findById deve retornar null para UUID inexistente")
    void findByIdNullParaIdInexistente() {
        assertNull(service.findById(UUID.randomUUID()));
    }
}
