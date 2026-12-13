package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;

public interface GeradorComprovante {
    String gerar(Pedido pedido, String codigoAutorizacao);
}
