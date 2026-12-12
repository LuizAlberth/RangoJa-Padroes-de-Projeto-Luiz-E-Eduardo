package br.udesc.ceavi.ppr.rangoja.dominio;

public enum CanalVenda {
    APLICATIVO("Aplicativo RangoJá"),
    BALCAO("Balcão (Retirada Local)"),
    TELEFONE("Atendimento Telefônico");

    private final String descricao;

    CanalVenda(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}