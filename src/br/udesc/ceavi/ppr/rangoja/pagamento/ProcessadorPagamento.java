package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;

public interface ProcessadorPagamento {
    String autorizar(Pedido pedido);
}
