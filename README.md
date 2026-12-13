# RangoJá — Plataforma de Pedidos e Delivery

Núcleo de domínio em **Java puro (Java 17+)** para uma plataforma local de pedidos e entregas voltada a restaurantes, lanchonetes e confeitarias do Alto Vale do Itajaí (Ibirama/SC). Projeto desenvolvido na disciplina **55PPR — Padrões de Projeto** (Engenharia de Software — UDESC CEAVI, Prof. Ivens Diego Müller).

## Integrantes do Grupo
- Eduardo Martins Reis
- Luiz Alberth Neppel

## Como Compilar e Executar

### Pelo IntelliJ IDEA
1. Abra a pasta raiz do projeto no IntelliJ IDEA.
2. Certifique-se de que o SDK configurado seja **Java 17 ou superior** (`File > Project Structure > Project`).
3. Execute o método `main` da classe `br.udesc.ceavi.ppr.rangoja.Main`.
4. No menu de console exibido, digite **`1`** para rodar automaticamente o roteiro completo de demonstração da Entrega 1 (ou utilize as opções `2` a `6` para interação manual).

### Pelo Terminal (Windows PowerShell)
A partir da pasta raiz do projeto:
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | javac -encoding UTF-8 -d out `@args
java -cp out br.udesc.ceavi.ppr.rangoja.Main
```

### Pelo Terminal (Linux / macOS)
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out br.udesc.ceavi.ppr.rangoja.Main
```

## Funcionalidades Implementadas — Entrega 1 (`v1.0`)
- **RF01 — Cadastro de restaurantes e cardápios:** Gestão de estabelecimentos e itens com nome, descrição, preço (`BigDecimal` com arredondamento comercial `HALF_UP`), categoria e tempo de preparo.
- **RF02 — Criação de pedidos e cálculo de subtotal:** Composição de pedidos com múltiplos itens e congelamento do preço unitário no momento da compra.
- **RF03 — Configurações globais e identificadores únicos (Singleton):** Controle centralizado e *thread-safe* de raio máximo de entrega, taxa de serviço, taxa de entrega e taxa de atendimento telefônico (`ConfiguracaoPlataforma`), além da geração sequencial de códigos (`PED-000001`, `PED-000002`...).
- **RF04 — Pedidos por canal de venda (Factory Method):** Criadores especializados para **Aplicativo**, **Balcão** e **Telefone**, aplicando validações e regras de cobrança específicas de cada canal.
- **RF05 — Provedores de pagamento (Abstract Factory):** Famílias compatíveis de validador antifraude, processador de autorização e gerador de comprovante para os provedores **ValePay** (Pix/carteira digital) e **IbiraBank** (cartão de crédito/débito).

## Documentação
- [Padrões de Projeto, Análise Crítica e Diagrama Geral (E1)](docs/padroes.md)
- [Arquitetura e Regras de Dependência](docs/arquitetura.md)
- [Esboço Inicial do Modelo de Domínio (Etapa 0)](docs/modelo-dominio.md)

## Declaração de Uso de IA
Ferramentas de inteligência artificial generativa foram utilizadas como apoio na revisão arquitetural, refinamento de estrutura de código e validação de diagramas Mermaid. Todo o código-fonte foi implementado, testado e compreendido pelos integrantes do grupo.