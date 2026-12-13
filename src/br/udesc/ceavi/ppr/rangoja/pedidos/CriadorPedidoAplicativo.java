package br.udesc.ceavi.ppr.rangoja.pedidos;

import br.udesc.ceavi.ppr.rangoja.configuracao.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.CanalVenda;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.servicos.GeradorIdPedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class CriadorPedidoAplicativo extends CriadorPedido {

    public CriadorPedidoAplicativo(ConfiguracaoPlataforma configuracao, GeradorIdPedido geradorId) {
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
        if (cliente.getEndereco() == null || cliente.getEndereco().isBlank()) {
            throw new IllegalArgumentException("Pedidos pelo aplicativo exigem endereço de entrega.");
        }
        validarRaioEntrega(distanciaKm);

        Pedido pedido = new Pedido(codigo, cliente, restaurante, CanalVenda.APLICATIVO);
        for (ItemPedido item : itens) {
            pedido.adicionarItem(item.getItem(), item.getQuantidade());
        }

        BigDecimal taxaServico = pedido.calcularSubtotal()
                .multiply(configuracao.getPercentualTaxaServico())
                .setScale(2, RoundingMode.HALF_UP);

        pedido.setDistanciaKm(distanciaKm);
        pedido.setTaxaEntrega(configuracao.getTaxaEntregaPadrao());
        pedido.setTaxaServico(taxaServico);
        pedido.setTaxaAtendimento(BigDecimal.ZERO);

        return pedido;
    }
}
