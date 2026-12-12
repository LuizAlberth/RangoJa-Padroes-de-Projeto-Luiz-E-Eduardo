package br.udesc.ceavi.ppr.rangoja.dominio;

import java.util.Objects;

public class Entregador {
    private final long codigo;
    private final String nome;
    private final String veiculo;
    private boolean disponivel;

    public Entregador(long codigo, String nome, String veiculo) {
        this.codigo = codigo;
        this.nome = Objects.requireNonNull(nome, "Nome obrigatório");
        this.veiculo = Objects.requireNonNull(veiculo, "Veículo obrigatório");
        this.disponivel = true;
    }

    public long getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getVeiculo() {
        return veiculo;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    @Override
    public String toString() {
        return String.format("%s (#%d - %s)", nome, codigo, veiculo);
    }
}
