# Arquitetura — Divisão de pacotes

Pacote raiz: `br.udesc.ceavi.ppr.rangoja`

| Pacote | Responsabilidade | Padrão | Entrega |
|---|---|---|---|
| `configuracao` | Configurações globais da plataforma | Singleton | E1 |
| `dominio` | Entidades e enums do negócio (Restaurante, ItemCardapio, Pedido, ItemPedido, Cliente, Entregador, CanalVenda, Categoria) | — | E1 |
| `servicos` | Catálogo de restaurantes (RF01) e geração de IDs de pedido (RF03) | — | E1 |
| `pedidos` | Criação de pedidos por canal de venda | Factory Method | E1 |
| `pagamento` | Interfaces de produtos e fábrica abstrata, serviço de pagamento | Abstract Factory | E1 |
| `pagamento.pagfacil` | Família de objetos do provedor PagFacil | Abstract Factory | E1 |
| `pagamento.bancodovale` | Família de objetos do provedor BancoDoVale | Abstract Factory | E1 |
| `console` | Menu de console e interação com o usuário | — | E1 (menu mínimo); E3 (menu final) |
| *(a criar na E2)* `checkout`, `rastreamento`, `extras`, `lanche` | Builder, Adapter, Facade, Decorator | — | E2 |
| *(a criar na E3)* `frete`, `cupons`, `relatorios`, `status`, `carrinho`, `cozinha` | Strategy, Template Method, Observer, Command | — | E3 |

## Regras de dependência
1. `Main` é o único ponto de composição: cria `ConfiguracaoPlataforma` (via `getInstance()`) e injeta as dependências nos colaboradores.
2. `dominio` não depende de nenhum outro pacote do projeto.
3. `pedidos` e `pagamento` dependem de interfaces e de `dominio`. Somente `pagamento.pagfacil` e `pagamento.bancodovale` conhecem implementações concretas.
4. `console` depende de `servicos`, `pedidos` e `pagamento`, nunca de implementações específicas de provedor.
5. Nenhuma classe chama `ConfiguracaoPlataforma.getInstance()` fora de `Main`.
