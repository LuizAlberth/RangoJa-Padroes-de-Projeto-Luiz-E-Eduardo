package br.udesc.ceavi.ppr.rangoja.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Pedido {
    private final String codigo;
    private final Cliente cliente;
    private final Restaurante restaurante;
    private final CanalVenda canalVenda;
    private final LocalDateTime dataHoraCriacao;
    private final List<ItemPedido> itens;

    private StatusPedido status;
    private BigDecimal taxaEntrega;
    private BigDecimal taxaServico;
    private BigDecimal taxaAtendimento;
    private double distanciaKm;
    private boolean pago;

    public Pedido(String codigo, Cliente cliente, Restaurante restaurante, CanalVenda canalVenda) {
        this.codigo = Objects.requireNonNull(codigo, "Código obrigatório");
        this.cliente = Objects.requireNonNull(cliente, "Cliente obrigatório");
        this.restaurante = Objects.requireNonNull(restaurante, "Restaurante obrigatório");
        this.canalVenda = Objects.requireNonNull(canalVenda, "Canal obrigatório");
        this.dataHoraCriacao = LocalDateTime.now();
        this.itens = new ArrayList<>();
        this.status = StatusPedido.RECEBIDO;
        this.taxaEntrega = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.taxaServico = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.taxaAtendimento = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.pago = false;
    }

    public void adicionarItem(ItemConsumivel item, int quantidade) {
        this.itens.add(new ItemPedido(item, quantidade));
    }

    public BigDecimal calcularSubtotal() {
        return itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularTotal() {
        return calcularSubtotal()
                .add(taxaEntrega)
                .add(taxaServico)
                .add(taxaAtendimento)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public CanalVenda getCanalVenda() {
        return canalVenda;
    }

    public LocalDateTime getDataHoraCriacao() {
        return dataHoraCriacao;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = Objects.requireNonNull(status);
    }

    public BigDecimal getTaxaEntrega() {
        return taxaEntrega;
    }

    public void setTaxaEntrega(BigDecimal taxaEntrega) {
        this.taxaEntrega = taxaEntrega.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxaServico() {
        return taxaServico;
    }

    public void setTaxaServico(BigDecimal taxaServico) {
        this.taxaServico = taxaServico.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxaAtendimento() {
        return taxaAtendimento;
    }

    public void setTaxaAtendimento(BigDecimal taxaAtendimento) {
        this.taxaAtendimento = taxaAtendimento.setScale(2, RoundingMode.HALF_UP);
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public boolean isPago() {
        return pago;
    }

    public void marcarComoPago() {
        this.pago = true;
    }
}
