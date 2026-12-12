package br.udesc.ceavi.ppr.rangoja.servicos;

import java.util.concurrent.atomic.AtomicInteger;

public class GeradorIdPedido {
    private final AtomicInteger sequencia = new AtomicInteger(0);

    public String proximoCodigo() {
        int numero = sequencia.incrementAndGet();
        return String.format("PED-%06d", numero);
    }
}
