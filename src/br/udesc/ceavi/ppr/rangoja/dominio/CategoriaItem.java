package br.udesc.ceavi.ppr.rangoja.dominio;

public enum CategoriaItem {
    LANCHE("Lanche"),
    PRATO_FEITO("Prato Feito"),
    CONFEITARIA("Confeitaria e Cucas"),
    PASTEL("Pastel e Salgados"),
    BEBIDA("Bebida"),
    SOBREMESA("Sobremesa");

    private final String descricao;

    CategoriaItem(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}