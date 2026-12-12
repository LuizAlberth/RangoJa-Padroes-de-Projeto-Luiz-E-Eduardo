package br.udesc.ceavi.ppr.rangoja.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ItemCardapio implements ItemConsumivel {
    private final String id;
    private final String nome;
    private final String descricao;
    private final BigDecimal preco;
    private final CategoriaItem categoria;
    private final int tempoPreparoMinutos;

    public ItemCardapio(String id, String nome, String descricao, BigDecimal preco,
                        CategoriaItem categoria, int tempoPreparoMinutos) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O preço do item não pode ser negativo.");
        }
        if (tempoPreparoMinutos <= 0) {
            throw new IllegalArgumentException("O tempo de preparo deve ser maior que zero.");
        }
        this.id = Objects.requireNonNull(id, "ID obrigatório");
        this.nome = Objects.requireNonNull(nome, "Nome obrigatório");
        this.descricao = Objects.requireNonNull(descricao, "Descrição obrigatória");
        this.preco = preco.setScale(2, RoundingMode.HALF_UP);
        this.categoria = Objects.requireNonNull(categoria, "Categoria obrigatória");
        this.tempoPreparoMinutos = tempoPreparoMinutos;
    }

    public String getId() {
        return id;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    @Override
    public BigDecimal getPreco() {
        return preco;
    }

    public CategoriaItem getCategoria() {
        return categoria;
    }

    @Override
    public int getTempoPreparoMinutos() {
        return tempoPreparoMinutos;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - R$ %s (%d min)",
                id, nome, categoria.getDescricao(), preco, tempoPreparoMinutos);
    }
}
