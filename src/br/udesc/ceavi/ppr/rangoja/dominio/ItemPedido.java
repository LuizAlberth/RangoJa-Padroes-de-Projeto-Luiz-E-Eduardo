package br.udesc.ceavi.ppr.rangoja.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ItemPedido {
    private final ItemConsumivel item;
    private final int quantidade;
    private final BigDecimal precoUnitarioCongelado;

    public ItemPedido(ItemConsumivel item, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        this.item = Objects.requireNonNull(item, "Item obrigatório");
        this.quantidade = quantidade;
        this.precoUnitarioCongelado = item.getPreco().setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularSubtotal() {
        return precoUnitarioCongelado
                .multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public ItemConsumivel getItem() {
        return item;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitarioCongelado() {
        return precoUnitarioCongelado;
    }

    @Override
    public String toString() {
        return String.format("%dx %s (R$ %s un.) = R$ %s",
                quantidade, item.getNome(), precoUnitarioCongelado, calcularSubtotal());
    }
}
