package br.udesc.ceavi.ppr.rangoja.pagamento.valepay;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;

import java.util.UUID;

public class ProcessadorValePay implements ProcessadorPagamento {

    @Override
    public String autorizar(Pedido pedido) {
        String sufixo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "VP-PIX-" + sufixo;
    }
}
