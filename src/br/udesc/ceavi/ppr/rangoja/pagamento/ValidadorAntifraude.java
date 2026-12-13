package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;

public interface ValidadorAntifraude {
    boolean aprovar(Pedido pedido);
    String getMotivoRecusa();
}
