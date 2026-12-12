package br.udesc.ceavi.ppr.rangoja.configuracao;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ConfiguracaoPlataforma {

    private static final ConfiguracaoPlataforma INSTANCIA = new ConfiguracaoPlataforma();

    private BigDecimal percentualTaxaServico;
    private double raioMaximoEntregaKm;
    private BigDecimal taxaEntregaPadrao;
    private BigDecimal taxaAtendimentoTelefone;

    private ConfiguracaoPlataforma() {
        // Valores padrão para operação em Ibirama e região
        this.percentualTaxaServico = new BigDecimal("0.05"); // 5%
        this.raioMaximoEntregaKm = 12.0;
        this.taxaEntregaPadrao = new BigDecimal("7.50");
        this.taxaAtendimentoTelefone = new BigDecimal("3.00");
    }

    public static ConfiguracaoPlataforma getInstance() {
        return INSTANCIA;
    }

    public synchronized BigDecimal getPercentualTaxaServico() {
        return percentualTaxaServico;
    }

    public synchronized void setPercentualTaxaServico(BigDecimal percentualTaxaServico) {
        if (percentualTaxaServico == null || percentualTaxaServico.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Percentual da taxa de serviço inválido.");
        }
        this.percentualTaxaServico = percentualTaxaServico;
    }

    public synchronized double getRaioMaximoEntregaKm() {
        return raioMaximoEntregaKm;
    }

    public synchronized void setRaioMaximoEntregaKm(double raioMaximoEntregaKm) {
        if (raioMaximoEntregaKm <= 0) {
            throw new IllegalArgumentException("Raio máximo deve ser maior que zero.");
        }
        this.raioMaximoEntregaKm = raioMaximoEntregaKm;
    }

    public synchronized BigDecimal getTaxaEntregaPadrao() {
        return taxaEntregaPadrao;
    }

    public synchronized void setTaxaEntregaPadrao(BigDecimal taxaEntregaPadrao) {
        if (taxaEntregaPadrao == null || taxaEntregaPadrao.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taxa de entrega inválida.");
        }
        this.taxaEntregaPadrao = taxaEntregaPadrao.setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized BigDecimal getTaxaAtendimentoTelefone() {
        return taxaAtendimentoTelefone;
    }

    public synchronized void setTaxaAtendimentoTelefone(BigDecimal taxaAtendimentoTelefone) {
        if (taxaAtendimentoTelefone == null || taxaAtendimentoTelefone.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taxa de atendimento inválida.");
        }
        this.taxaAtendimentoTelefone = taxaAtendimentoTelefone.setScale(2, RoundingMode.HALF_UP);
    }
}