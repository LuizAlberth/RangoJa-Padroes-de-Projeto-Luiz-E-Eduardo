package br.udesc.ceavi.ppr.rangoja.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Restaurante {
    private final String id;
    private final String nome;
    private final String bairro;
    private boolean aberto;
    private final List<ItemCardapio> cardapio;

    public Restaurante(String id, String nome, String bairro) {
        this.id = Objects.requireNonNull(id, "ID obrigatório");
        this.nome = Objects.requireNonNull(nome, "Nome obrigatório");
        this.bairro = Objects.requireNonNull(bairro, "Bairro obrigatório");
        this.aberto = true;
        this.cardapio = new ArrayList<>();
    }

    public void adicionarItemCardapio(ItemCardapio item) {
        Objects.requireNonNull(item, "Item não pode ser nulo");
        this.cardapio.add(item);
    }

    public Optional<ItemCardapio> buscarItemPorId(String itemId) {
        return cardapio.stream()
                .filter(i -> i.getId().equalsIgnoreCase(itemId))
                .findFirst();
    }

    public List<ItemCardapio> getCardapio() {
        return Collections.unmodifiableList(cardapio);
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getBairro() {
        return bairro;
    }

    public boolean isAberto() {
        return aberto;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) — Bairro %s [%s]",
                nome, id, bairro, aberto ? "Aberto" : "Fechado");
    }
}
