# Padrões de Projeto — RangoJá (Entrega 1)

Documentação das decisões arquiteturais e dos padrões criacionais aplicados no núcleo da plataforma **RangoJá** (requisitos **RF01** a **RF05**).

---

## 1. Singleton — `ConfiguracaoPlataforma` (RF03)

### Problema no domínio
A plataforma precisa manter parâmetros operacionais globais — como o raio máximo de entrega em quilômetros, a taxa de entrega padrão, o percentual de taxa de serviço do aplicativo e a taxa fixa de atendimento telefônico — acessíveis de forma consistente por diferentes fluxos de criação de pedidos. Permitir múltiplas instâncias independentes dessa configuração poderia fazer com que canais distintos calculassem valores divergentes ou validassem raios de entrega desatualizados após um ajuste administrativo.

### Classes participantes
- **Singleton:** `src/br/udesc/ceavi/ppr/rangoja/configuracao/ConfiguracaoPlataforma.java`
- **Ponto de composição (obtém a instância):** `src/br/udesc/ceavi/ppr/rangoja/Main.java`
- **Clientes por injeção de dependência:**
  - `src/br/udesc/ceavi/ppr/rangoja/pedidos/CriadorPedido.java` (e suas subclasses `CriadorPedidoAplicativo`, `CriadorPedidoBalcao`, `CriadorPedidoTelefone`)
  - `src/br/udesc/ceavi/ppr/rangoja/console/MenuConsole.java`

### Diagrama de classes

```mermaid
classDiagram
    class ConfiguracaoPlataforma {
        -static final ConfiguracaoPlataforma INSTANCIA
        -BigDecimal percentualTaxaServico
        -double raioMaximoEntregaKm
        -BigDecimal taxaEntregaPadrao
        -BigDecimal taxaAtendimentoTelefone
        -ConfiguracaoPlataforma()
        +static getInstance() ConfiguracaoPlataforma
        +getPercentualTaxaServico() BigDecimal
        +setPercentualTaxaServico(BigDecimal) void
        +getRaioMaximoEntregaKm() double
        +setRaioMaximoEntregaKm(double) void
        +getTaxaEntregaPadrao() BigDecimal
        +setTaxaEntregaPadrao(BigDecimal) void
        +getTaxaAtendimentoTelefone() BigDecimal
        +setTaxaAtendimentoTelefone(BigDecimal) void
    }

    class Main {
        +static main(String[] args) void
    }

    class CriadorPedido {
        <<abstract>>
        #ConfiguracaoPlataforma configuracao
        #CriadorPedido(ConfiguracaoPlataforma, GeradorIdPedido)
    }

    class MenuConsole {
        -ConfiguracaoPlataforma configuracao
        +MenuConsole(ConfiguracaoPlataforma, ...)
    }

    Main ..> ConfiguracaoPlataforma : chama getInstance()
    Main ..> CriadorPedido : injeta instancia
    Main ..> MenuConsole : injeta instancia
    CriadorPedido --> ConfiguracaoPlataforma : usa
    MenuConsole --> ConfiguracaoPlataforma : usa
```

### Alternativa descartada
- **Constantes estáticas (`public static final`) ou variáveis globais mutáveis (`public static`):** Constantes impediriam a alteração das taxas e do raio em tempo de execução (como demonstrado no menu de configurações). Já campos estáticos mutáveis expostos diretamente eliminariam o encapsulamento e impediriam a validação de valores inválidos (como raio negativo) e o controle de concorrência.
- **Passagem primitiva de todos os parâmetros em cada chamada:** Exigiria repassar quatro valores isolados por toda a cadeia de chamadas de criação de pedidos, aumentando a assinatura dos métodos sem garantir uma fonte única de verdade.

### Análise crítica: riscos do Singleton e como evitamos dependência escondida
Embora resolva o compartilhamento de estado global único, o padrão Singleton traz riscos conhecidos na engenharia de software:
1. **Dependência escondida (acoplamento oculto):** Quando classes de domínio ou serviço chamam `ConfiguracaoPlataforma.getInstance()` internamente, a assinatura de seus construtores omite que elas dependem de uma configuração externa.
2. **Dificuldade em testes isolados:** Estado global compartilhado pode vazar alterações de um cenário para outro e dificulta substituir a configuração em testes unitários.
3. **Concorrência:** Sem sincronização adequada, leituras e atualizações simultâneas podem observar estado inconsistente.

**Como mitigamos esses riscos no RangoJá:**
- **Injeção de dependência a partir de um ponto único de composição:** Nenhuma classe de domínio, pedido ou console invoca `ConfiguracaoPlataforma.getInstance()`. Apenas `Main.java` obtém a instância única e a injeta explicitamente via construtor em `CriadorPedido` e `MenuConsole`. Assim, as dependências ficam declaradas nas assinaturas dos construtores.
- **Segurança para threads (*thread-safety*):** Utilizamos inicialização ansiosa (`private static final ConfiguracaoPlataforma INSTANCIA = new ConfiguracaoPlataforma()`), garantida como atômica pelo carregamento de classes da JVM, combinada com métodos `synchronized` de leitura e escrita e validação defensiva nos *setters*.

---

## 2. Factory Method — Criação de Pedidos por Canal (RF04)

### Problema no domínio
O RangoJá recebe pedidos por três canais de venda distintos: **Aplicativo**, **Balcão** e **Telefone**. Cada canal possui regras próprias de validação e composição de taxas:
- **Aplicativo:** exige endereço de entrega, valida o raio máximo da plataforma e cobra taxa de entrega padrão + taxa percentual de serviço.
- **Balcão:** retirada no estabelecimento, portanto dispensa endereço, ignora raio de entrega e isenta o pedido de taxas de entrega, serviço e atendimento.
- **Telefone:** exige telefone de contato, valida o raio máximo e cobra taxa de entrega padrão + taxa fixa de atendimento telefônico (sem taxa digital de aplicativo).

Centralizar essas variações em condicionais espalhadas acoplaria o código cliente às regras específicas de cada canal.

### Classes participantes
- **Creator abstrato:** `src/br/udesc/ceavi/ppr/rangoja/pedidos/CriadorPedido.java`
- **Concrete Creators:**
  - `src/br/udesc/ceavi/ppr/rangoja/pedidos/CriadorPedidoAplicativo.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pedidos/CriadorPedidoBalcao.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pedidos/CriadorPedidoTelefone.java`
- **Product:** `src/br/udesc/ceavi/ppr/rangoja/dominio/Pedido.java`

### Diagrama de classes

```mermaid
classDiagram
    class CriadorPedido {
        <<abstract>>
        #ConfiguracaoPlataforma configuracao
        -GeradorIdPedido geradorId
        +criarPedido(Cliente, Restaurante, List~ItemPedido~, double) Pedido
        #instanciarPedido(String, Cliente, Restaurante, List~ItemPedido~, double)* Pedido
        #validarRaioEntrega(double) void
    }

    class CriadorPedidoAplicativo {
        #instanciarPedido(...) Pedido
    }

    class CriadorPedidoBalcao {
        #instanciarPedido(...) Pedido
    }

    class CriadorPedidoTelefone {
        #instanciarPedido(...) Pedido
    }

    class Pedido {
        -String codigo
        -CanalVenda canalVenda
        -BigDecimal taxaEntrega
        -BigDecimal taxaServico
        -BigDecimal taxaAtendimento
        +calcularSubtotal() BigDecimal
        +calcularTotal() BigDecimal
    }

    CriadorPedido <|-- CriadorPedidoAplicativo
    CriadorPedido <|-- CriadorPedidoBalcao
    CriadorPedido <|-- CriadorPedidoTelefone
    CriadorPedido ..> Pedido : cria
```

### Alternativa descartada
- **Fábrica simples estática com `switch(CanalVenda)` (`Simple Factory`):** Concentraria todas as regras de validação e cálculo de taxas de todos os canais em um único método condicional. A cada novo canal adicionado futuramente (como Totem de Autoatendimento ou WhatsApp), seria obrigatório modificar essa classe central, violando o **Princípio Aberto/Fechado (OCP)** e aumentando a complexidade ciclomática. Com o Factory Method, novos canais são adicionados criando uma nova subclasse de `CriadorPedido` sem alterar os criadores existentes.

---

## 3. Abstract Factory — Provedores de Pagamento (RF05)

### Problema no domínio
Para liquidar os pedidos, a plataforma integra diferentes provedores financeiros — **ValePay** (focado em pagamento instantâneo/Pix local) e **IbiraBank** (focado em cartão de crédito e débito regional). Cada provedor exige três componentes que precisam operar em conjunto e ser compatíveis entre si:
1. Um **validador antifraude** (ex.: limite de R$ 500,00 para liquidação instantânea no ValePay vs. limite de R$ 2.500,00 e exigência de telefone para entregas no IbiraBank);
2. Um **processador de pagamento** (gera chave de transação `VP-PIX-...` ou código `IBK-NSU-...`);
3. Um **gerador de comprovante** (layout e campos específicos de cada instituição).

Misturar objetos de provedores diferentes (por exemplo, aprovar no antifraude do ValePay e emitir comprovante do IbiraBank) geraria inconsistência operacional e fiscal.

### Classes participantes
- **Abstract Factory:** `src/br/udesc/ceavi/ppr/rangoja/pagamento/ProvedorPagamentoFactory.java`
- **Abstract Products:**
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/ValidadorAntifraude.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/ProcessadorPagamento.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/GeradorComprovante.java`
- **Client:** `src/br/udesc/ceavi/ppr/rangoja/pagamento/ServicoPagamento.java`
- **Família Concreta 1 (ValePay):**
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/valepay/ValePayFactory.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/valepay/AntifraudeValePay.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/valepay/ProcessadorValePay.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/valepay/ComprovanteValePay.java`
- **Família Concreta 2 (IbiraBank):**
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/ibirabank/IbiraBankFactory.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/ibirabank/AntifraudeIbiraBank.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/ibirabank/ProcessadorIbiraBank.java`
  - `src/br/udesc/ceavi/ppr/rangoja/pagamento/ibirabank/ComprovanteIbiraBank.java`

### Diagrama de classes

```mermaid
classDiagram
    class ProvedorPagamentoFactory {
        <<interface>>
        +getNomeProvedor() String
        +criarValidadorAntifraude() ValidadorAntifraude
        +criarProcessadorPagamento() ProcessadorPagamento
        +criarGeradorComprovante() GeradorComprovante
    }

    class ValidadorAntifraude {
        <<interface>>
        +aprovar(Pedido) boolean
        +getMotivoRecusa() String
    }

    class ProcessadorPagamento {
        <<interface>>
        +autorizar(Pedido) String
    }

    class GeradorComprovante {
        <<interface>>
        +gerar(Pedido, String) String
    }

    class ServicoPagamento {
        +processarPagamento(Pedido, ProvedorPagamentoFactory) ResultadoPagamento
    }

    class ValePayFactory
    class IbiraBankFactory

    class AntifraudeValePay
    class ProcessadorValePay
    class ComprovanteValePay

    class AntifraudeIbiraBank
    class ProcessadorIbiraBank
    class ComprovanteIbiraBank

    ProvedorPagamentoFactory <|.. ValePayFactory
    ProvedorPagamentoFactory <|.. IbiraBankFactory

    ValidadorAntifraude <|.. AntifraudeValePay
    ValidadorAntifraude <|.. AntifraudeIbiraBank

    ProcessadorPagamento <|.. ProcessadorValePay
    ProcessadorPagamento <|.. ProcessadorIbiraBank

    GeradorComprovante <|.. ComprovanteValePay
    GeradorComprovante <|.. ComprovanteIbiraBank

    ServicoPagamento ..> ProvedorPagamentoFactory : usa
    ServicoPagamento ..> ValidadorAntifraude : usa
    ServicoPagamento ..> ProcessadorPagamento : usa
    ServicoPagamento ..> GeradorComprovante : usa

    ValePayFactory ..> AntifraudeValePay : cria
    ValePayFactory ..> ProcessadorValePay : cria
    ValePayFactory ..> ComprovanteValePay : cria

    IbiraBankFactory ..> AntifraudeIbiraBank : cria
    IbiraBankFactory ..> ProcessadorIbiraBank : cria
    IbiraBankFactory ..> ComprovanteIbiraBank : cria
```

### Alternativa descartada
- **Instanciação direta via condicionais dentro de `ServicoPagamento`:** Faria com que `ServicoPagamento` conhecesse todas as classes concretas de todos os provedores (`AntifraudeValePay`, `ProcessadorIbiraBank`, etc.), exigindo blocos `if/else` repetidos para cada etapa do fluxo. Além de violar a inversão de dependência (DIP), abriria margem para erros de programação onde componentes de famílias diferentes fossem combinados acidentalmente.

---

## 4. Diagrama de Classes Geral — Entrega 1

Visão integrada dos pacotes e relacionamentos ativos na tag `v1.0`:

```mermaid
classDiagram
    class Main {
        +static main(String[] args) void
    }

    class MenuConsole {
        +iniciar() void
        +executarDemonstracaoCompletaE1() void
    }

    class ConfiguracaoPlataforma {
        -static final ConfiguracaoPlataforma INSTANCIA
        +static getInstance() ConfiguracaoPlataforma
    }

    class CatalogoRestaurantes {
        +cadastrar(Restaurante) void
        +buscarPorId(String) Optional~Restaurante~
        +listarTodos() List~Restaurante~
    }

    class GeradorIdPedido {
        +proximoCodigo() String
    }

    class Restaurante {
        -String id
        -String nome
        -String bairro
        -boolean aberto
        +adicionarItemCardapio(ItemCardapio) void
    }

    class ItemConsumivel {
        <<interface>>
        +getNome() String
        +getPreco() BigDecimal
    }

    class ItemCardapio {
        -String id
        -String nome
        -BigDecimal preco
        -CategoriaItem categoria
    }

    class Cliente {
        -String id
        -String nome
        -String telefone
        -String endereco
    }

    class Pedido {
        -String codigo
        -CanalVenda canalVenda
        -StatusPedido status
        -boolean pago
        +calcularSubtotal() BigDecimal
        +calcularTotal() BigDecimal
    }

    class ItemPedido {
        -int quantidade
        -BigDecimal precoUnitarioCongelado
        +calcularSubtotal() BigDecimal
    }

    class CriadorPedido {
        <<abstract>>
        +criarPedido(...) Pedido
    }

    class ServicoPagamento {
        +processarPagamento(Pedido, ProvedorPagamentoFactory) ResultadoPagamento
    }

    class ProvedorPagamentoFactory {
        <<interface>>
    }

    Main --> MenuConsole
    Main --> ConfiguracaoPlataforma
    Main --> CatalogoRestaurantes
    Main --> GeradorIdPedido
    Main --> CriadorPedido
    Main --> ServicoPagamento
    Main --> ProvedorPagamentoFactory

    MenuConsole --> CatalogoRestaurantes
    MenuConsole --> CriadorPedido
    MenuConsole --> ServicoPagamento
    MenuConsole --> ProvedorPagamentoFactory

    CriadorPedido --> ConfiguracaoPlataforma
    CriadorPedido --> GeradorIdPedido
    CriadorPedido ..> Pedido

    CatalogoRestaurantes o-- Restaurante
    Restaurante *-- ItemCardapio
    ItemConsumivel <|.. ItemCardapio
    Pedido *-- ItemPedido
    ItemPedido --> ItemConsumivel
    Pedido --> Cliente
    Pedido --> Restaurante
    ServicoPagamento ..> ProvedorPagamentoFactory
    ServicoPagamento ..> Pedido
```