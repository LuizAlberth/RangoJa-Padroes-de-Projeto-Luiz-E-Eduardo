package br.udesc.ceavi.ppr.rangoja.pedidos;

import br.udesc.ceavi.ppr.rangoja.configuracao.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.servicos.GeradorIdPedido;

import java.util.List;
import java.util.Objects;

public abstract class CriadorPedido {

    protected final ConfiguracaoPlataforma configuracao;
    private final GeradorIdPedido geradorId;

    protected CriadorPedido(ConfiguracaoPlataforma configuracao, GeradorIdPedido geradorId) {
        this.configuracao = Objects.requireNonNull(configuracao, "Configuração da plataforma obrigatória.");
        this.geradorId = Objects.requireNonNull(geradorId, "Gerador de ID obrigatório.");
    }

    public Pedido criarPedido(Cliente cliente, Restaurante restaurante, List<ItemPedido> itens, double distanciaKm) {
        Objects.requireNonNull(cliente, "Cliente obrigatório.");
        Objects.requireNonNull(restaurante, "Restaurante obrigatório.");

        if (!restaurante.isAberto()) {
            throw new IllegalStateException("O restaurante " + restaurante.getNome() + " está fechado no momento.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido deve conter ao menos um item.");
        }

        String codigo = geradorId.proximoCodigo();
        return instanciarPedido(codigo, cliente, restaurante, itens, distanciaKm);
    }

    protected abstract Pedido instanciarPedido(
            String codigo,
            Cliente cliente,
            Restaurante restaurante,
            List<ItemPedido> itens,
            double distanciaKm
    );

    protected void validarRaioEntrega(double distanciaKm) {
        if (distanciaKm < 0) {
            throw new IllegalArgumentException("A distância de entrega não pode ser negativa.");
        }
        double raioMaximo = configuracao.getRaioMaximoEntregaKm();
        if (distanciaKm > raioMaximo) {
            throw new IllegalArgumentException(String.format(
                    "Distância de %.1f km excede o raio máximo permitido (%.1f km).",
                    distanciaKm, raioMaximo
            ));
        }
    }
}
