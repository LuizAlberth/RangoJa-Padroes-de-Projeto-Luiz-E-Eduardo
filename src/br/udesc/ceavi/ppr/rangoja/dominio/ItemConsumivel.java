package br.udesc.ceavi.ppr.rangoja.dominio;

import java.math.BigDecimal;

public interface ItemConsumivel {
    String getNome();
    String getDescricao();
    BigDecimal getPreco();
    int getTempoPreparoMinutos();
}
