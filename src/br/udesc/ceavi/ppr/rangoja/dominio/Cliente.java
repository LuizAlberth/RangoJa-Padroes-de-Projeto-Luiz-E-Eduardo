package br.udesc.ceavi.ppr.rangoja.dominio;

import java.util.Objects;

public class Cliente {
    private final String id;
    private final String nome;
    private final String telefone;
    private final String endereco;

    public Cliente(String id, String nome, String telefone, String endereco) {
        this.id = Objects.requireNonNull(id, "ID obrigatório");
        this.nome = Objects.requireNonNull(nome, "Nome obrigatório");
        this.telefone = Objects.requireNonNull(telefone, "Telefone obrigatório");
        this.endereco = Objects.requireNonNull(endereco, "Endereço obrigatório");
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    @Override
    public String toString() {
        return String.format("%s (Tel: %s | End: %s)", nome, telefone, endereco);
    }
}
