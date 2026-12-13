package br.udesc.ceavi.ppr.rangoja;

import br.udesc.ceavi.ppr.rangoja.configuracao.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.console.MenuConsole;
import br.udesc.ceavi.ppr.rangoja.dominio.CanalVenda;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProvedorPagamentoFactory;
import br.udesc.ceavi.ppr.rangoja.pagamento.ServicoPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.ibirabank.IbiraBankFactory;
import br.udesc.ceavi.ppr.rangoja.pagamento.valepay.ValePayFactory;
import br.udesc.ceavi.ppr.rangoja.pedidos.CriadorPedido;
import br.udesc.ceavi.ppr.rangoja.pedidos.CriadorPedidoAplicativo;
import br.udesc.ceavi.ppr.rangoja.pedidos.CriadorPedidoBalcao;
import br.udesc.ceavi.ppr.rangoja.pedidos.CriadorPedidoTelefone;
import br.udesc.ceavi.ppr.rangoja.servicos.CatalogoRestaurantes;
import br.udesc.ceavi.ppr.rangoja.servicos.GeradorIdPedido;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        // Ponto único de composição: o Singleton é obtido aqui e injetado nos colaboradores
        ConfiguracaoPlataforma configuracao = ConfiguracaoPlataforma.getInstance();
        GeradorIdPedido geradorId = new GeradorIdPedido();
        CatalogoRestaurantes catalogo = new CatalogoRestaurantes();

        // Factory Method: um criador específico para cada canal de venda
        Map<CanalVenda, CriadorPedido> criadoresPorCanal = new EnumMap<>(CanalVenda.class);
        criadoresPorCanal.put(CanalVenda.APLICATIVO, new CriadorPedidoAplicativo(configuracao, geradorId));
        criadoresPorCanal.put(CanalVenda.BALCAO, new CriadorPedidoBalcao(configuracao, geradorId));
        criadoresPorCanal.put(CanalVenda.TELEFONE, new CriadorPedidoTelefone(configuracao, geradorId));

        // Abstract Factory: famílias compatíveis de objetos por provedor de pagamento
        List<ProvedorPagamentoFactory> provedores = List.of(
                new ValePayFactory(),
                new IbiraBankFactory()
        );
        ServicoPagamento servicoPagamento = new ServicoPagamento();

        MenuConsole menu = new MenuConsole(
                configuracao,
                catalogo,
                criadoresPorCanal,
                provedores,
                servicoPagamento
        );
        menu.iniciar();
    }
}