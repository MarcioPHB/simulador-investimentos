package com.caixaverso.resource;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Parametros para simulacao de financiamento")
public class SimulationRequest {

    @Schema(description = "Valor principal da operacao", example = "1000.00", required = true)
    @NotNull(message = "valorInicial e obrigatorio")
    @DecimalMin(value = "0.01", message = "valorInicial deve ser maior que zero")
    public BigDecimal valorInicial;

    @Schema(description = "Taxa de juros mensal em % (ex: 1.5 para 1,5% a.m.)", example = "1.5", required = true)
    @NotNull(message = "taxaJurosMensal e obrigatoria")
    @DecimalMin(value = "0.01", message = "taxaJurosMensal deve ser maior que zero")
    public BigDecimal taxaJurosMensal;

    @Schema(description = "Prazo em meses", example = "12", required = true)
    @Min(value = 1, message = "prazoMeses deve ser pelo menos 1")
    public int prazoMeses;
}
