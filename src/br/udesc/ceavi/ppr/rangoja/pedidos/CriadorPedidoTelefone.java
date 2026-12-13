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

public class CriadorPedidoTelefone extends CriadorPedido {

    public CriadorPedidoTelefone(ConfiguracaoPlataforma configuracao, GeradorIdPedido geradorId) {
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
        if (cliente.getTelefone() == null || cliente.getTelefone().isBlank()) {
            throw new IllegalArgumentException("Pedidos por telefone exigem um número de contato válido.");
        }
        validarRaioEntrega(distanciaKm);

        Pedido pedido = new Pedido(codigo, cliente, restaurante, CanalVenda.TELEFONE);
        for (ItemPedido item : itens) {
            pedido.adicionarItem(item.getItem(), item.getQuantidade());
        }

        pedido.setDistanciaKm(distanciaKm);
        pedido.setTaxaEntrega(configuracao.getTaxaEntregaPadrao());
        pedido.setTaxaServico(BigDecimal.ZERO);
        pedido.setTaxaAtendimento(configuracao.getTaxaAtendimentoTelefone());

        return pedido;
    }
}
