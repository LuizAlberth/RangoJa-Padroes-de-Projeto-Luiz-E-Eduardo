package br.udesc.ceavi.ppr.rangoja.pedidos;

import br.udesc.ceavi.ppr.rangoja.configuracao.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.CanalVenda;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.servicos.GeradorIdPedido;

import java.math.BigDecimal;
import java.util.List;

public class CriadorPedidoBalcao extends CriadorPedido {

    public CriadorPedidoBalcao(ConfiguracaoPlataforma configuracao, GeradorIdPedido geradorId) {
        super(configuracao, geradorId);
    }

    @Override
    protected Pedido instanciarPedido(
            String codigo,
            Cliente cliente,
            Restaurante restaurante,
            List<ItemPedido> itens,
            double distanciaKm
    ) {
        Pedido pedido = new Pedido(codigo, cliente, restaurante, CanalVenda.BALCAO);
        for (ItemPedido item : itens) {
            pedido.adicionarItem(item.getItem(), item.getQuantidade());
        }

        pedido.setDistanciaKm(0.0);
        pedido.setTaxaEntrega(BigDecimal.ZERO);
        pedido.setTaxaServico(BigDecimal.ZERO);
        pedido.setTaxaAtendimento(BigDecimal.ZERO);

        return pedido;
    }
}