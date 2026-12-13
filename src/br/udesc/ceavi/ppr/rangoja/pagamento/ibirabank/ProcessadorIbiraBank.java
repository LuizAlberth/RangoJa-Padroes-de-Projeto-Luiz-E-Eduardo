package br.udesc.ceavi.ppr.rangoja.pagamento.ibirabank;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;

import java.util.concurrent.ThreadLocalRandom;

public class ProcessadorIbiraBank implements ProcessadorPagamento {

    @Override
    public String autorizar(Pedido pedido) {
        int nsu = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "IBK-NSU-" + nsu;
    }
}