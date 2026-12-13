package br.udesc.ceavi.ppr.rangoja.console;

import br.udesc.ceavi.ppr.rangoja.configuracao.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.CanalVenda;
import br.udesc.ceavi.ppr.rangoja.dominio.CategoriaItem;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemCardapio;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProvedorPagamentoFactory;
import br.udesc.ceavi.ppr.rangoja.pagamento.ResultadoPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.ServicoPagamento;
import br.udesc.ceavi.ppr.rangoja.pedidos.CriadorPedido;
import br.udesc.ceavi.ppr.rangoja.servicos.CatalogoRestaurantes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class MenuConsole {

    private final ConfiguracaoPlataforma configuracao;
    private final CatalogoRestaurantes catalogo;
    private final Map<CanalVenda, CriadorPedido> criadoresPorCanal;
    private final List<ProvedorPagamentoFactory> provedoresPagamento;
    private final ServicoPagamento servicoPagamento;
    private final List<Pedido> pedidosRealizados;
    private final Scanner scanner;

    public MenuConsole(
            ConfiguracaoPlataforma configuracao,
            CatalogoRestaurantes catalogo,
            Map<CanalVenda, CriadorPedido> criadoresPorCanal,
            List<ProvedorPagamentoFactory> provedoresPagamento,
            ServicoPagamento servicoPagamento
    ) {
        this.configuracao = configuracao;
        this.catalogo = catalogo;
        this.criadoresPorCanal = criadoresPorCanal;
        this.provedoresPagamento = provedoresPagamento;
        this.servicoPagamento = servicoPagamento;
        this.pedidosRealizados = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        carregarDadosIniciais();

        boolean executando = true;
        while (executando) {
            exibirMenuPrincipal();
            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> executarDemonstracaoCompletaE1();
                case "2" -> listarRestaurantesECardapios();
                case "3" -> cadastrarNovoRestauranteOuItem();
                case "4" -> criarEPagarPedidoInterativo();
                case "5" -> gerenciarConfiguracoesGlobais();
                case "6" -> listarPedidosRealizados();
                case "0" -> {
                    System.out.println("Encerrando RangoJá. Até logo!");
                    executando = false;
                }
                default -> System.out.println("Opção inválida. Escolha um número do menu.");
            }
        }
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n================ RANGOJÁ — CONSOLE (E1) ================");
        System.out.println("1 - Executar roteiro de demonstração completa (RF01 a RF05)");
        System.out.println("2 - Listar restaurantes e cardápios (RF01)");
        System.out.println("3 - Cadastrar restaurante ou item no cardápio (RF01)");
        System.out.println("4 - Criar e pagar pedido por canal (RF02, RF04, RF05)");
        System.out.println("5 - Visualizar/alterar configurações globais (RF03)");
        System.out.println("6 - Listar pedidos registrados");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    public void executarDemonstracaoCompletaE1() {
        System.out.println("\n>>> INICIANDO DEMONSTRAÇÃO AUTOMÁTICA DA ENTREGA 1 <<<");

        // 1. Singleton (RF03)
        System.out.println("\n[1] Configurações Globais da Plataforma (Singleton):");
        System.out.printf("    - Raio máximo de entrega: %.1f km%n", configuracao.getRaioMaximoEntregaKm());
        System.out.printf("    - Taxa de serviço (App):  %s%%%n",
                configuracao.getPercentualTaxaServico().multiply(new BigDecimal("100")));
        System.out.printf("    - Taxa de entrega padrão: R$ %s%n", configuracao.getTaxaEntregaPadrao());
        System.out.printf("    - Taxa atendimento Tel.:  R$ %s%n", configuracao.getTaxaAtendimentoTelefone());

        // 2. Catálogo (RF01)
        System.out.println("\n[2] Restaurantes cadastrados em Ibirama (RF01):");
        for (Restaurante r : catalogo.listarTodos()) {
            System.out.println("    * " + r + " (" + r.getCardapio().size() + " itens)");
        }

        Restaurante cucaria = catalogo.buscarPorId("REST-01").orElseThrow();
        Restaurante hamburgueria = catalogo.buscarPorId("REST-02").orElseThrow();

        Cliente clienteApp = new Cliente("CLI-01", "Mariana Becker", "(47) 99123-4567", "Rua Dr. Getúlio Vargas, 410 - Centro");
        Cliente clienteBalcao = new Cliente("CLI-02", "Carlos Schmitt", "(47) 98844-1122", "");
        Cliente clienteTelefone = new Cliente("CLI-03", "Dona Tereza Krauss", "(47) 3357-2090", "Rua Nereu Ramos, 88 - Bela Vista");

        // 3. Factory Method por canal (RF02 e RF04) + Abstract Factory (RF05)
        System.out.println("\n[3] Criando e pagando Pedido via APLICATIVO (Factory Method + ValePay):");
        List<ItemPedido> itensApp = List.of(
                new ItemPedido(hamburgueria.buscarItemPorId("ITEM-201").orElseThrow(), 2),
                new ItemPedido(hamburgueria.buscarItemPorId("ITEM-203").orElseThrow(), 2)
        );
        Pedido pedidoApp = criadoresPorCanal.get(CanalVenda.APLICATIVO)
                .criarPedido(clienteApp, hamburgueria, itensApp, 4.2);
        pedidosRealizados.add(pedidoApp);
        processarEImprimirPagamento(pedidoApp, provedoresPagamento.get(0));

        System.out.println("\n[4] Criando e pagando Pedido no BALCÃO (Factory Method + IbiraBank):");
        List<ItemPedido> itensBalcao = List.of(
                new ItemPedido(cucaria.buscarItemPorId("ITEM-101").orElseThrow(), 1),
                new ItemPedido(cucaria.buscarItemPorId("ITEM-102").orElseThrow(), 2)
        );
        Pedido pedidoBalcao = criadoresPorCanal.get(CanalVenda.BALCAO)
                .criarPedido(clienteBalcao, cucaria, itensBalcao, 0.0);
        pedidosRealizados.add(pedidoBalcao);
        processarEImprimirPagamento(pedidoBalcao, provedoresPagamento.get(1));

        System.out.println("\n[5] Criando e pagando Pedido por TELEFONE (Factory Method + IbiraBank):");
        List<ItemPedido> itensTel = List.of(
                new ItemPedido(hamburgueria.buscarItemPorId("ITEM-202").orElseThrow(), 1)
        );
        Pedido pedidoTel = criadoresPorCanal.get(CanalVenda.TELEFONE)
                .criarPedido(clienteTelefone, hamburgueria, itensTel, 6.5);
        pedidosRealizados.add(pedidoTel);
        processarEImprimirPagamento(pedidoTel, provedoresPagamento.get(1));

        // 4. Validação de regra de negócio (raio máximo do Singleton)
        System.out.println("\n[6] Testando validação de raio máximo (25.0 km > 12.0 km):");
        try {
            criadoresPorCanal.get(CanalVenda.APLICATIVO)
                    .criarPedido(clienteApp, hamburgueria, itensApp, 25.0);
        } catch (IllegalArgumentException e) {
            System.out.println("    Bloqueio esperado acionado: " + e.getMessage());
        }

        System.out.println("\n>>> DEMONSTRAÇÃO CONCLUÍDA COM SUCESSO <<<");
    }

    private void processarEImprimirPagamento(Pedido pedido, ProvedorPagamentoFactory factory) {
        ResultadoPagamento resultado = servicoPagamento.processarPagamento(pedido, factory);
        System.out.println("    Status: " + resultado.mensagem());
        if (resultado.aprovado()) {
            System.out.println(resultado.comprovante());
        }
    }

    private void listarRestaurantesECardapios() {
        System.out.println("\n--- RESTAURANTES E CARDÁPIOS ---");
        for (Restaurante restaurante : catalogo.listarTodos()) {
            System.out.println("\n" + restaurante);
            for (ItemCardapio item : restaurante.getCardapio()) {
                System.out.println("   " + item);
            }
        }
    }

    private void cadastrarNovoRestauranteOuItem() {
        System.out.println("\n1 - Cadastrar novo restaurante");
        System.out.println("2 - Adicionar item a um restaurante existente");
        System.out.print("Escolha: ");
        String escolha = scanner.nextLine().trim();

        try {
            if ("1".equals(escolha)) {
                System.out.print("ID do restaurante (ex: REST-03): ");
                String id = scanner.nextLine().trim();
                System.out.print("Nome: ");
                String nome = scanner.nextLine().trim();
                System.out.print("Bairro em Ibirama: ");
                String bairro = scanner.nextLine().trim();
                catalogo.cadastrar(new Restaurante(id, nome, bairro));
                System.out.println("Restaurante cadastrado com sucesso!");
            } else if ("2".equals(escolha)) {
                System.out.print("ID do restaurante: ");
                String restId = scanner.nextLine().trim();
                Optional<Restaurante> restOpt = catalogo.buscarPorId(restId);
                if (restOpt.isEmpty()) {
                    System.out.println("Restaurante não encontrado.");
                    return;
                }
                System.out.print("ID do item (ex: ITEM-301): ");
                String itemId = scanner.nextLine().trim();
                System.out.print("Nome do item: ");
                String nome = scanner.nextLine().trim();
                System.out.print("Descrição: ");
                String desc = scanner.nextLine().trim();
                System.out.print("Preço (ex: 24.90): ");
                BigDecimal preco = new BigDecimal(scanner.nextLine().trim());
                System.out.print("Tempo de preparo (minutos): ");
                int tempo = Integer.parseInt(scanner.nextLine().trim());

                restOpt.get().adicionarItemCardapio(
                        new ItemCardapio(itemId, nome, desc, preco, CategoriaItem.LANCHE, tempo)
                );
                System.out.println("Item adicionado ao cardápio!");
            }
        } catch (Exception e) {
            System.out.println("Erro ao cadastrar: " + e.getMessage());
        }
    }

    private void criarEPagarPedidoInterativo() {
        try {
            listarRestaurantesECardapios();
            System.out.print("\nDigite o ID do restaurante: ");
            Restaurante restaurante = catalogo.buscarPorId(scanner.nextLine().trim())
                    .orElseThrow(() -> new IllegalArgumentException("Restaurante não encontrado."));

            System.out.print("Nome do cliente: ");
            String nomeCliente = scanner.nextLine().trim();
            System.out.print("Telefone: ");
            String telefone = scanner.nextLine().trim();
            System.out.print("Endereço (deixe vazio se for Balcão): ");
            String endereco = scanner.nextLine().trim();
            Cliente cliente = new Cliente("CLI-MANUAL", nomeCliente, telefone, endereco);

            List<ItemPedido> itens = new ArrayList<>();
            while (true) {
                System.out.print("ID do item para adicionar (ou 'FIM' para encerrar): ");
                String itemId = scanner.nextLine().trim();
                if ("FIM".equalsIgnoreCase(itemId)) {
                    break;
                }
                ItemCardapio item = restaurante.buscarItemPorId(itemId)
                        .orElseThrow(() -> new IllegalArgumentException("Item não encontrado."));
                System.out.print("Quantidade: ");
                int qtd = Integer.parseInt(scanner.nextLine().trim());
                itens.add(new ItemPedido(item, qtd));
                System.out.println("Item adicionado!");
            }

            System.out.println("Canal de venda: 1-Aplicativo | 2-Balcão | 3-Telefone");
            String canalOp = scanner.nextLine().trim();
            CanalVenda canal = switch (canalOp) {
                case "1" -> CanalVenda.APLICATIVO;
                case "2" -> CanalVenda.BALCAO;
                case "3" -> CanalVenda.TELEFONE;
                default -> throw new IllegalArgumentException("Canal inválido.");
            };

            double distancia = 0.0;
            if (canal != CanalVenda.BALCAO) {
                System.out.print("Distância até o cliente (km): ");
                distancia = Double.parseDouble(scanner.nextLine().trim());
            }

            Pedido pedido = criadoresPorCanal.get(canal).criarPedido(cliente, restaurante, itens, distancia);
            pedidosRealizados.add(pedido);
            System.out.printf("Pedido %s criado! Total: R$ %s%n", pedido.getCodigo(), pedido.calcularTotal());

            System.out.println("Escolha o provedor de pagamento:");
            for (int i = 0; i < provedoresPagamento.size(); i++) {
                System.out.printf("%d - %s%n", i + 1, provedoresPagamento.get(i).getNomeProvedor());
            }
            int idxProvedor = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idxProvedor < 0 || idxProvedor >= provedoresPagamento.size()) {
                throw new IllegalArgumentException("Provedor inválido.");
            }

            processarEImprimirPagamento(pedido, provedoresPagamento.get(idxProvedor));
        } catch (Exception e) {
            System.out.println("Não foi possível concluir o pedido: " + e.getMessage());
        }
    }

    private void gerenciarConfiguracoesGlobais() {
        System.out.println("\n--- CONFIGURAÇÕES GLOBAIS (SINGLETON) ---");
        System.out.printf("1. Raio máximo de entrega: %.1f km%n", configuracao.getRaioMaximoEntregaKm());
        System.out.printf("2. Taxa de serviço App:    %s%%%n",
                configuracao.getPercentualTaxaServico().multiply(new BigDecimal("100")));
        System.out.printf("3. Taxa entrega padrão:    R$ %s%n", configuracao.getTaxaEntregaPadrao());
        System.out.printf("4. Taxa atendimento Tel.:  R$ %s%n", configuracao.getTaxaAtendimentoTelefone());
        System.out.print("Deseja alterar o raio máximo de entrega? (S/N): ");

        if ("S".equalsIgnoreCase(scanner.nextLine().trim())) {
            try {
                System.out.print("Novo raio máximo (km): ");
                double novoRaio = Double.parseDouble(scanner.nextLine().trim());
                configuracao.setRaioMaximoEntregaKm(novoRaio);
                System.out.println("Raio atualizado globalmente!");
            } catch (Exception e) {
                System.out.println("Valor inválido: " + e.getMessage());
            }
        }
    }

    private void listarPedidosRealizados() {
        System.out.println("\n--- PEDIDOS REGISTRADOS ---");
        if (pedidosRealizados.isEmpty()) {
            System.out.println("Nenhum pedido criado ainda.");
            return;
        }
        for (Pedido p : pedidosRealizados) {
            System.out.printf("%s | %s | Canal: %s | Total: R$ %s | Pago: %s%n",
                    p.getCodigo(),
                    p.getRestaurante().getNome(),
                    p.getCanalVenda().getDescricao(),
                    p.calcularTotal(),
                    p.isPago() ? "SIM" : "NÃO");
        }
    }

    private void carregarDadosIniciais() {
        Restaurante cucaria = new Restaurante("REST-01", "Cucaria & Café Dona Hilda", "Centro");
        cucaria.adicionarItemCardapio(new ItemCardapio(
                "ITEM-101", "Cuca de Farofa com Banana", "Receita tradicional assada na hora",
                new BigDecimal("28.00"), CategoriaItem.CONFEITARIA, 20));
        cucaria.adicionarItemCardapio(new ItemCardapio(
                "ITEM-102", "Café Coado Colonial 500ml", "Café passado na hora sem açúcar",
                new BigDecimal("9.50"), CategoriaItem.BEBIDA, 5));

        Restaurante hamburgueria = new Restaurante("REST-02", "Rio Hercílio Burger", "Ponto Chic");
        hamburgueria.adicionarItemCardapio(new ItemCardapio(
                "ITEM-201", "X-Hercílio Artesanal", "Pão brioche, blend 180g, queijo colonial e maionese verde",
                new BigDecimal("34.90"), CategoriaItem.LANCHE, 25));
        hamburgueria.adicionarItemCardapio(new ItemCardapio(
                "ITEM-202", "Combo Família Vale", "2 X-Hercílio + porção de fritas rústicas + refrigerante 2L",
                new BigDecimal("79.90"), CategoriaItem.LANCHE, 35));
        hamburgueria.adicionarItemCardapio(new ItemCardapio(
                "ITEM-203", "Suco Natural de Laranja 400ml", "Espremido na hora",
                new BigDecimal("8.50"), CategoriaItem.BEBIDA, 5));

        catalogo.cadastrar(cucaria);
        catalogo.cadastrar(hamburgueria);
    }
}
