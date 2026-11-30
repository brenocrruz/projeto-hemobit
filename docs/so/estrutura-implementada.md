# Estrutura de pacotes implementada (Parte 3)

Implementação da proposta C.3 do planejamento: o código passou de pacotes por camada (`controller`, `service`, `repository`, `domain`, `dto`) para **pacotes por contexto e, dentro de cada contexto, por camada**, conforme o [ADR 0002](./arquitetura/adr/0002-monolito-modular-na-parte-3.md). O sistema continua sendo uma única aplicação e uma única imagem Docker.

## Árvore de pacotes

```
com.hemobit.hemobit
├── estoque
│   ├── apresentacao: EstoqueController, EstoqueOpcoesController, HemocomponenteController
│   ├── negocio/aplicacao: EstoqueOpcoesDTO, HemocomponenteRequestDTO, HemocomponenteResponseDTO, HemocomponenteService, TipoHemocomponenteDTO
│   ├── negocio/dominio: CodigoBolsa, Hemocomponente, PeriodoDeValidade, StatusHemocomponente, TipoHemocomponente
│   └── dados: HemocomponenteRepository
├── requisicao
│   ├── apresentacao: JornadaPageController, ProfissionalSolicitanteController, SolicitacaoController
│   ├── negocio/aplicacao: HistoricoSolicitacaoDTO, MudancaStatusDTO, ProfissionalSolicitanteService, SolicitacaoRequestDTO, SolicitacaoResponseDTO, SolicitacaoService
│   ├── negocio/dominio: HistoricoSolicitacao, Prioridade, ProfissionalSolicitante, QuantidadeDeBolsas, Solicitacao, StatusSolicitacao
│   └── dados: HistoricoSolicitacaoRepository, ProfissionalSolicitanteRepository, SolicitacaoRepository
├── expedicao
│   ├── apresentacao: RotaApiController, RotaController, VeiculoController
│   ├── negocio/aplicacao: RotaRequestDTO, RotaResponseDTO, RotaService, VeiculoService
│   ├── negocio/dominio: Rota, StatusVeiculo, Veiculo
│   └── dados: RotaRepository, VeiculoRepository
├── captacao
│   ├── apresentacao: CadastroApiController, CadastroPageController, DoadorController
│   ├── negocio/aplicacao: CadastroService, CadastrosDTO, DoadorService
│   ├── negocio/dominio: Doacao, Doador, UnidadeColeta
│   └── dados: DoacaoRepository, DoadorRepository, UnidadeColetaRepository
├── indicadores
│   ├── apresentacao: AnaliseProbabilisticaController, DashboardContagensController, DashboardController, IndicadoresController
│   ├── negocio/aplicacao: AnaliseProbabilisticaService, AnaliseTipoDTO, DashboardContagensDTO, EstatisticaService, IndicadoresDTO
│   └── dados: AnaliseRepository
├── compartilhado
│   ├── apresentacao: HomeController, UnidadeSaudeController
│   ├── negocio/aplicacao: CompatibilidadeService, UnidadeSaudeService
│   ├── negocio/dominio: Localidade, TipoSanguineo, UnidadeSaude
│   └── dados: LocalidadeRepository, UnidadeSaudeRepository
├── aed, benchmark, observabilidade, rede, telemetria, util   (módulos transversais, fora dos contextos)
└── HemobitApplication
```

## Camadas dentro de cada contexto

| Pacote | Camada | O que fica nele |
|---|---|---|
| `apresentacao` | Apresentação | Controllers REST e de páginas |
| `negocio.aplicacao` | Aplicação | Serviços (casos de uso) e DTOs de entrada e saída |
| `negocio.dominio` | Domínio | Entidades, objetos de valor e enums, com as regras do negócio |
| `dados` | Dados | Repositórios Spring Data |

Os DTOs ficam na camada de aplicação porque os serviços os recebem e devolvem; assim a aplicação não depende da apresentação.

## Contextos e quem depende de quem

| Contexto | Pode depender de |
|---|---|
| Compartilhado (tipo sanguíneo, localidade, unidade de saúde, compatibilidade) | Nenhum outro contexto |
| Captação | Compartilhado |
| Expedição | Compartilhado |
| Estoque | Captação e Compartilhado; de Requisição só em `Hemocomponente` (veja o desvio 1) |
| Requisição | Estoque e Compartilhado |
| Indicadores | Qualquer um (só lê); ninguém depende de Indicadores |

## Como a regra é verificada

O teste `src/test/java/com/hemobit/hemobit/arquitetura/ArquiteturaTest.java` (ArchUnit) roda no `mvn verify`, portanto na esteira de CI, e falha se alguém quebrar uma destas regras:

1. Apresentação não é acessada por nenhuma camada; Aplicação só é acessada pela Apresentação; Domínio só é acessado por Apresentação, Aplicação e Dados.
2. O domínio não depende do Spring nem de apresentação, aplicação ou dados.
3. A apresentação só usa a camada de dados nos quatro controllers listados no desvio 2.
4. As setas entre contextos da tabela acima.

## Desvios conhecidos

1. **Estoque e Requisição se conhecem.** `Hemocomponente` guarda a `Solicitacao` à qual a bolsa está reservada (relação JPA `@ManyToOne`), e `Solicitacao` usa `Hemocomponente` para reservar. O ideal seria só a Requisição conhecer o Estoque. Trocar a relação por um identificador muda o mapeamento e as consultas derivadas, então fica como evolução; o teste permite esse único ponto.
2. **Quatro controllers leem repositórios direto**: `EstoqueOpcoesController`, `RotaApiController`, `DashboardContagensController` e `IndicadoresController`. O teste congela essa lista: um quinto controller nessa situação quebra a esteira.
3. **Anotações JPA no domínio** (`jakarta.persistence`), como já declarado na seção C do planejamento. O domínio não importa nada do Spring.
4. **Repositórios são interfaces do Spring Data** na camada de dados, usadas direto pela aplicação, sem portas próprias no domínio.
5. **Módulos transversais** (`aed`, `benchmark`, `observabilidade`, `rede`, `telemetria`, `util`) ficam fora dos contextos, porque são trabalhos de outras disciplinas e não pertencem a um único contexto.

## Como os testes acompanham

Cada teste foi para o pacote da classe que ele testa (por exemplo, `HemocomponenteTest` em `estoque.negocio.dominio`). O suporte `RepositoriosEmMemoria`, usado por testes de vários contextos, ficou público em `com.hemobit.hemobit.testes`.
