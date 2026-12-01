# 🩸 Hemobit

### Gestão e Distribuição Inteligente de Hemocomponentes

[![CI/CD Pipeline](https://github.com/brenocrruz/projeto-hemobit/actions/workflows/ci.yml/badge.svg)](https://github.com/brenocrruz/projeto-hemobit/actions/workflows/ci.yml)
[![Deploy](https://img.shields.io/badge/deploy-online-brightgreen)](https://hemobit.onrender.com/)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-green)](https://spring.io/projects/spring-boot)

Projeto desenvolvido para o **Projeto Integrador III — ADS 2026.2**, da **CESAR School**, integrando as disciplinas de **Programação Orientada a Objetos**, **Algoritmos e Estruturas de Dados**, **Estatística e Probabilidade**, **Infraestrutura de Software** e **Infraestrutura de Comunicação**.

---

## 📖 Sobre o Projeto

### O Problema

A rede de sangue precisa garantir o **componente certo** (compatível e dentro da validade), no **lugar certo**, no **tempo certo** e na **temperatura certa**. Falhas nesse processo geram:

- Desabastecimento de hemocomponentes.
- Descarte de bolsas por vencimento.
- Risco à vida do paciente.

Falta uma plataforma que integre **estoque**, **compatibilidade**, **roteirização** e **monitoramento da cadeia fria**.

### A Solução

O **Hemobit** é uma aplicação web que funciona como uma camada facilitadora entre o **profissional solicitante** (hospital) e a **operação do centro de hemocomponentes** (hemocentro). O sistema organiza o fluxo operacional e torna as informações mais acessíveis e rastreáveis, **sem substituir decisões clínicas**.

### Funcionalidades do MVP

- Cadastro e autenticação de usuários e hospitais.
- Cadastro e gestão de hemocomponentes (CH, CP, PFC).
- Controle de estoque e validade (FEFO).
- Chatbot dentro da aplicação web para solicitações.
- Criação e acompanhamento de requisições.
- Compatibilidade ABO/Rh didática.
- Grafo de rotas limitado com cálculo de caminho mínimo.
- Telemetria simulada (GPS, temperatura, timestamps).
- Dashboard operacional com indicadores estatísticos.
- Alertas de estoque, validade, atraso, desvio de rota e temperatura.

### Público-Alvo

| Perfil | Responsabilidades |
|--------|-------------------|
| **Profissional solicitante** | Usa o chatbot para consultar, iniciar e acompanhar solicitações. |
| **Funcionário do centro** | Analisa solicitações, consulta estoque, separa unidades, prepara e acompanha transportes. |
| **Gestor** | Acompanha indicadores, alertas, estoque e desempenho operacional. |

### Limites e Premissas

> ⚠️ **Projeto acadêmico e didático.** Uso exclusivo de **dados sintéticos** (LGPD). A compatibilidade ABO/Rh é **didática** e não substitui protocolos clínicos. GPS, temperatura e telemetria são **simulados**. O sistema não decide indicação de transfusão.

---

## 🏗️ Arquitetura

A aplicação segue uma arquitetura em camadas:

```
Usuário → Web/Chatbot → API REST → Regras de Negócio → Banco de Dados → Monitoramento → Dashboard/Estatística
```

### Estrutura do Repositório

```
projeto-hemobit/
├── src/main/java/com/hemobit/hemobit/
│   ├── aed/              # Algoritmos e Estruturas de Dados
│   ├── benchmark/        # Benchmark de detecção de vencimento
│   ├── observabilidade/  # Métricas do estoque para o Prometheus e o Grafana
│   ├── rede/             # Métricas de rede e painel de monitoramento
│   ├── telemetria/       # Simulador e ingestão de telemetria
│   ├── util/             # Utilitários
│   └── <contexto>/       # estoque, requisicao, expedicao, captacao, indicadores, compartilhado
│       ├── apresentacao/       # Controllers
│       ├── negocio/aplicacao/  # Serviços e DTOs
│       ├── negocio/dominio/    # Entidades, objetos de valor e regras
│       └── dados/              # Repositórios Spring Data
├── src/main/resources/
├── src/test/             # Testes automatizados
├── docs/
│   ├── historias_de_usuario.md
│   ├── poo/              # Documentação de POO
│   ├── specs/            # Especificações SDD dos agregados
│   ├── aed/              # Documentação de AED
│   ├── rsd/              # Documentação de RSD
│   └── evidencias/       # Evidências de execução do Docker
├── data/                 # Dados sintéticos
├── infra/                # Configuração do Nginx e do PostgreSQL (pg_hba)
├── scripts/              # Script de benchmarking de rede
├── .github/workflows/    # Pipeline CI/CD
├── .env.example          # Modelo das variáveis de ambiente
├── .gitignore            # Arquivos ignorados pelo Git
├── compose.yaml          # Orquestração dos containers
└── Dockerfile            # Build multi-stage da aplicação
```
### Contextos e camadas

O código está organizado em pacotes por contexto delimitado (`estoque`, `requisicao`, `expedicao`, `captacao`, `indicadores` e `compartilhado`). Dentro de cada contexto há quatro camadas: `apresentacao` (controllers), `negocio.aplicacao` (serviços), `negocio.dominio` (entidades, objetos de valor e regras) e `dados` (repositórios). O mapa completo e as regras de dependência estão em [docs/so/estrutura-implementada.md](./docs/so/estrutura-implementada.md).

As regras são verificadas automaticamente pelo `ArquiteturaTest` (ArchUnit), que roda no `mvn verify` do CI: o domínio não depende de Spring nem de outras camadas, `compartilhado` não depende de nenhum contexto, `captacao` e `expedicao` só dependem de `compartilhado`, e nenhum contexto depende de `indicadores`.

### Desvios conhecidos

- **Estoque e requisição:** `estoque` conhece `requisicao` apenas pela reserva da bolsa (`Hemocomponente` aponta para `Solicitacao`). É o único acoplamento entre os dois contextos e está coberto por uma regra do `ArquiteturaTest`.
- **Controllers com acesso a repositórios:** `EstoqueOpcoesController`, `RotaApiController`, `DashboardContagensController` e `IndicadoresController` leem repositórios diretamente, sem serviço de aplicação. A exceção é declarada no teste de arquitetura.
- **JPA no domínio:** as entidades usam anotações JPA. O domínio não depende de Spring, mas depende de `jakarta.persistence`.

### TDD e BDD

O pipeline roda os cenários Cucumber (`src/test/resources/features`) e os testes unitários no job `build`; sem ele verde, a `main` não aceita o merge. O ciclo vermelho → verde → refatorar da regra "solicitação já atendida não pode ser cancelada" está no PR #31, em três commits: o cenário falhando, a implementação mínima e a extração de `validarTransicao`.

### Deploy e smoke test

Cada merge na `main` publica no Render. O workflow [`smoke-test.yml`](.github/workflows/smoke-test.yml) espera o deploy e verifica se `https://hemobit.onrender.com/` responde HTTP 200. Ele não confirma sozinho qual versão está no ar.

### Uso de IA

Usamos o Claude como assistente de desenvolvimento. Neste entregável ele ajudou na reorganização em pacotes por contexto (script de movimentação e ajuste de imports), na escrita do `ArquiteturaTest`, no cenário e nos testes do ciclo TDD e no workflow do smoke test. Todo código gerado foi revisado e executado por nós (`./mvnw verify`), e os commits e PRs foram feitos pelos integrantes do grupo.
---

## 🛠️ Tecnologias

| Camada | Tecnologia |
|--------|------------|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Persistência | Spring Data JPA + PostgreSQL |
| Frontend | HTML / CSS / Thymeleaf |
| Build | Maven |
| CI/CD | GitHub Actions + Render |
| Containerização | Docker + Docker Compose |
| Testes | JUnit + H2 em memória |
| Ferramentas | Git, GitHub, Jira, Figma, draw.io |
> **Restrição:** Não é permitido o uso de Lombok ou qualquer mecanismo de geração automática de código boilerplate.

---

## 👥 Equipe

| Integrante | E-mail CESAR School |
|------------|---------------------|
| Breno Luiz de Lima Cruz | [bllc@cesar.school](mailto:bllc@cesar.school) |
| Davi Magno Campelo do Nascimento | [dmcn@cesar.school](mailto:dmcn@cesar.school) |
| Lauan Goncalves dos Santos | [lgs5@cesar.school](mailto:lgs5@cesar.school) |
| Letícia Gomes da Silva | [lgs6@cesar.school](mailto:lgs6@cesar.school) |
| Lucas Felipe Barreto Cavalcante | [lfbc@cesar.school](mailto:lfbc@cesar.school) |
| Lucas Filipe de Lima Segundo | [lfls@cesar.school](mailto:lfls@cesar.school) |
| Mateus Valerino Barros de Santana | [mvbs2@cesar.school](mailto:mvbs2@cesar.school) |

### Histórico da Equipe

| Integrante | E-mail | Entrada | Saída |
|------------|--------|---------|-------|
| Nenhum registro | — | — | — |

---

## 🚀 Como Rodar o Projeto

### Pré-requisitos

- **Docker** instalado.
- **Docker Compose** disponível e funcionando.
- **Git** instalado.

### Passo a Passo (Via Docker - Recomendado)

1. Certifique-se de ter o **Docker** e o **Docker Compose** instalados e rodando.
2. Clone o repositório:

```bash
git clone https://github.com/brenocrruz/projeto-hemobit.git
cd projeto-hemobit
```
3. Copie o arquivo de exemplo de variáveis:
```bash
cp .env.example .env
```
4. Abra o arquivo .env, preencha POSTGRES_PASSWORD e SPRING_DATASOURCE_PASSWORD com a mesma senha do banco e defina uma senha exclusiva em GRAFANA_ADMIN_PASSWORD.
5. Suba os containers com o comando:
```bash
docker compose up -d --build
```
6. A aplicação estará disponível em http://localhost:8080 (atrás do proxy Nginx). O painel de rede e telemetria fica em http://localhost:8080/rede.
> ⚠️ **Atenção** O arquivo .env não vem no repositório por questões de segurança (está no .gitignore). É obrigatório criar o seu próprio arquivo .env a partir do .env.example antes de rodar o projeto pela primeira vez.

## Comandos úteis do Docker

### Consultar o estado dos containers:
```bash
docker compose ps
```
### Acompanhar os logs da aplicação:
```bash
docker compose logs -f
```
### Acompanhar apenas os logs da API:
```bash
docker compose logs -f app
```
### Acompanhar apenas os logs da API:
```bash
docker compose down
```
> **Persistência:** O banco PostgreSQL utiliza o volume nomeado postgres_data. Os dados são preservados ao executar docker compose down. Para remover também o volume e apagar os dados persistidos, utilize docker compose down -v.

### Variáveis de Ambiente

O arquivo `.env.example` contém o modelo das variáveis necessárias para executar o projeto com Docker. Copie-o para `.env` e configure os valores localmente.

| Variável | Descrição |
|----------|-----------|
| `POSTGRES_PASSWORD` | Senha utilizada pelo PostgreSQL. |
| `SPRING_DATASOURCE_PASSWORD` | Senha utilizada pela aplicação para acessar o banco de dados. |

*(As duas variáveis de senha devem corresponder à mesma senha do banco de dados).*

Para o deploy, as seguintes variáveis são configuradas no Render:

| Variável | Descrição |
|----------|-----------|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco |

---

## ☁️ Deploy e CI/CD

A aplicação está implantada e acessível publicamente:

🔗 **[https://hemobit.onrender.com/](https://hemobit.onrender.com/)**

### Pipeline de CI/CD

O projeto utiliza **GitHub Actions** para integração contínua e **Render** para deploy automatizado.

```
pull request → GitHub Actions (testes + cobertura JaCoCo + build da imagem) → merge na main → Render (Docker build + deploy)
```

- **Arquivo do pipeline:** [`.github/workflows/ci.yml`](.github/workflows/ci.yml)
- **Dockerfile:** [`Dockerfile`](Dockerfile)
- **Docker Compose:** [`compose.yaml`](compose.yaml)

---

## 📚 Disciplinas Integradas

O Hemobit é um projeto integrador: cada disciplina contribui com uma parte essencial do produto.

| Disciplina | Papel no Projeto | Artefatos |
|------------|------------------|-----------|
| **Programação Orientada a Objetos (POO)** | Constrói a aplicação web em Java/Spring Boot, modela o domínio e implementa as regras de negócio. | [Modelo de Domínio](./docs/poo/modelo-dominio.md) |
| **Algoritmos e Estruturas de Dados (AED)** | Projeta e implementa os algoritmos de roteirização, compatibilidade ABO/Rh e priorização FEFO. | [Escopo do Grafo](./docs/aed/escopo-grafo.md) · [Algoritmos em C](./src/main/c/) · [Algoritmos em Java](./src/main/java/com/hemobit/hemobit/aed/) · [Tradução Comentada (C/C++ ↔ Java)](./docs/aed/traducao/) |
| **Estatística e Probabilidade (EST)** | Transforma os dados de estoque, demanda e operação em indicadores e análises. | Em desenvolvimento |
| **Infraestrutura de Software (SO)** | Garante desempenho, concorrência, CI/CD e operação em nuvem. | [Pipeline CI/CD](./.github/workflows/ci.yml) · [Planejamento da remodelagem](./docs/so/arquitetura/Hemobit-planejamento-remodelagem.pdf) |
| **Infraestrutura de Comunicação (RSD)** | Define a arquitetura de comunicação entre unidades e a telemetria dos veículos. | [Contratos de API](./docs/rsd/contratos-api.md) · [Benchmarking](./docs/rsd/benchmarking.md) · [Plano de implantação](./docs/rsd/plano-implantacao.md) |

---

## 📦 Entregas — Programação Orientada a Objetos

> As entregas abaixo são referentes à disciplina de **Programação Orientada a Objetos**. Os artefatos das demais disciplinas estão listados na seção **Disciplinas Integradas**.

### 🟢 Entrega 01 — Histórias de Usuário e Protótipo Lo-Fi

**Data:** 31/08/2026

- **7 Histórias de Usuário** com cenários BDD.
- **Protótipo Lo-Fi** no Figma (mínimo 5 histórias).
- **Screencast** de apresentação do protótipo.

| Artefato | Link |
|----------|------|
| Histórias de Usuário + BDD | [docs/historias_de_usuario.md](./docs/historias_de_usuario.md) |
| Protótipo Lo-Fi (Figma) | [Acessar](https://www.figma.com/design/2i20Xk8HdRaHD5qzrYGwvJ/Untitled?node-id=0-1&p=f&t=owGOIf38YrcZiYnx-0) |
| Screencast | [Assistir no YouTube](https://youtu.be/DexqcjN694o) |

**Histórias contempladas:**

| ID | História |
|----|----------|
| HU01 | Cadastro e Gestão de Profissionais Solicitantes |
| HU02 | Cadastro e Manutenção de Hospitais Solicitantes |
| HU03 | Cadastro do Acervo de Hemocomponentes |
| HU04 | Registro e Entrada de Bolsas de Sangue no Estoque |
| HU05 | Consulta e Listagem do Estoque do Hemocentro |
| HU06 | Criação de Solicitação de Hemocomponentes |
| HU07 | Atualização do Status da Solicitação |

---
### 🟢 Entrega 02 — Implementação de Histórias (Parte 1)

**Data:** 21/09/2026

> As entregas abaixo são referentes à disciplina de Programação Orientada a Objetos. Os artefatos das demais disciplinas estão listados na seção Disciplinas Integradas.

#### 📌 Histórias de Usuário Implementadas

- **HU01 — Cadastro e Gestão de Profissionais Solicitantes**
  - Cadastro de profissionais solicitantes.
  - Consulta, atualização e exclusão de profissionais.
  - Validação de CRM/matrícula duplicado.

- **HU02 — Cadastro e Manutenção de Hospitais Solicitantes**
  - Cadastro de hospitais/unidades de saúde.
  - Consulta, atualização e exclusão de unidades.
  - Validação de CNPJ antes da persistência.
  - Bloqueio de cadastro com CNPJ inválido.

#### 🔀 Controle de Versão e Acompanhamento

- Commits de código realizados na branch `main`.
- Uso do issue/bug tracker do GitHub para acompanhamento das atividades.

#### 🎥 Screencasts

- **Demonstração do sistema**
  - Apresentação do funcionamento das duas User Stories.
  - Demonstração dos cenários positivos e negativos.
  - Execução da aplicação Spring Boot e utilização dos endpoints.
  - [▶️ Assistir ao screencast — Demonstração do sistema](https://youtu.be/uAxWwdji9dM)

- **Explicação do código**
  - Apresentação da implementação das duas User Stories.
  - Explicação das entidades, repositories, services e controllers.
  - Apresentação das regras de negócio e validações implementadas.
  - [▶️ Assistir ao screencast — Explicação do código](https://youtu.be/JKPvnHs35X8)


**Documentação técnica (POO):**
- [Modelo de domínio](docs/poo/modelo-dominio.md)
- [Padrão de projeto aplicado (DTO)](docs/poo/padroes-projeto.md)

---
### 🟢 Entrega 03 — Implementação de Histórias (Parte 2)

**Data:** 19/10/2026

#### 📌 Histórias implementadas

> **HU06 — Criação de Solicitação de Hemocomponentes**
>
> **Como** profissional solicitante, **quero** registrar uma requisição de hemocomponentes para o meu hospital, **para** dar início ao atendimento.
>
> - **Entrega:** `POST /solicitacoes` com hospital, tipo de hemocomponente, tipo sanguíneo do paciente, quantidade de bolsas e prioridade (rotina, urgente ou emergência).
> - **Regras:** quantidade inteira de 1 a 50 bolsas; todos os campos obrigatórios; hospital precisa existir. Nada é gravado se algo estiver errado.
> - **Resultado:** solicitação criada como `PENDENTE`, com código de identificação (`id`) e primeira linha no histórico.
> - **Erros:** 400 com mensagem clara, por exemplo "A quantidade solicitada deve ser de no mínimo 1 bolsa." ou "A quantidade máxima por solicitação é 50.".

> **HU07 — Atualização do Status da Solicitação pelo Centro Operacional**
>
> **Como** funcionário do centro, **quero** alterar o status das solicitações e atender os pedidos, **para** manter os hospitais informados sobre o andamento.
>
> - **Entrega:** `PUT /solicitacoes/{id}/status` (iniciar separação, cancelar, negar), `PUT /solicitacoes/{id}/atender`, `GET /solicitacoes/{id}/historico` e `GET /solicitacoes/{id}/bolsas`.
> - **Regras:** o pedido só anda para frente: `PENDENTE` pode ir para `EM_SEPARACAO`, `ATENDIDA`, `CANCELADA` ou `NEGADA`, e `EM_SEPARACAO` pode ir para `ATENDIDA`, `CANCELADA` ou `NEGADA`. `ATENDIDA`, `CANCELADA` e `NEGADA` são status finais e não mudam mais (o "Entregue" da história da Entrega 01 corresponde a `ATENDIDA`). Toda mudança grava quem fez e quando.
> - **Atendimento:** reserva as bolsas compatíveis (ABO/Rh, módulo do AED) que vencem primeiro (FEFO), ignorando bolsas vencidas. Se faltar bolsa compatível, responde 409 e nada é alterado.
> - **Erros:** 409 "Não é permitido alterar o status de solicitações já finalizadas." e "Estoque compatível insuficiente…".

#### 🧪 Testes automatizados

- `SolicitacaoServiceTest`: cenários da HU06 e da HU07 (validações, transições, histórico, atendimento FEFO + ABO/Rh, falta de estoque).
- `CompatibilidadeServiceTest`: os 64 pares receptor × doador conferidos contra a regra ABO/Rh.

#### 🔀 Controle de Versão e Acompanhamento

- Commits de código realizados na branch `main`, com frequência semanal.
- Issues/bug tracker do GitHub atualizados: [Ver issues](https://github.com/brenocrruz/projeto-hemobit/issues)

#### 🎥 Screencasts

- **Demonstração do sistema:** [▶️ Assistir](https://www.youtube.com/watch?v=NEd4m9DlYlM)
- **Explicação do código:** [▶️ Assistir](https://youtu.be/ns5ApMgaIzk)

#### 🖼️ Print da tela

![Atendimento de solicitação com bolsas compatíveis](./docs/poo/entrega-03-atendimento.png)

**Documentação técnica (POO):**
- [Modelo de domínio](docs/poo/modelo-dominio.md)
- [Backlog da Unidade 2](docs/poo/backlog-u2.md)
- [Dados e roteiro de demonstração](docs/poo/demo-entrega-03.md)

---

### 🟠 Entrega 04 — Implementação de Histórias (Parte 3) e Apresentação Final

**Data:** 09/11/2026

#### 📌 Histórias implementadas

> **HU04 — Registro e Entrada de Bolsas de Sangue no Estoque**
>
> **Como** funcionário do centro, **quero** dar entrada em novas bolsas no estoque, informando código, tipo do hemocomponente, grupo sanguíneo, data de coleta e data de validade, **para** manter a disponibilidade e o controle de validade atualizados.
>
> - **Entrega:** `POST /hemocomponentes`, formulário "Novo hemocomponente" da tela `/estoque` e `GET /hemocomponentes/estoque` (total disponível por tipo sanguíneo).
> - **Regras:** código da bolsa obrigatório e único; validade não pode ser anterior à produção nem a hoje; quantidade maior que zero; a doação de origem precisa existir, e o grupo sanguíneo e a data de coleta vêm dela (se o grupo for informado, precisa ser o da doação).
> - **Resultado:** bolsa gravada como `DISPONIVEL`, com o estoque do tipo sanguíneo incrementado e mostrado na tela logo após o cadastro.
> - **Erros:** 400 "Não é permitido cadastrar bolsas com data de validade vencida!" e 409 "Já existe uma bolsa cadastrada com o código ...".

> **HU05 — Consulta e Listagem do Estoque do Hemocentro**
>
> **Como** funcionário do centro ou gestor, **quero** visualizar e filtrar as bolsas armazenadas por tipo sanguíneo, tipo de componente e status, **para** tomar decisões operacionais rapidamente.
>
> - **Entrega:** `GET /hemocomponentes?tipoSanguineo=&status=&tipo=` (filtros opcionais e combináveis) e filtros da tela `/estoque`: grupo sanguíneo, hemocomponente, status, validade e busca por texto.
> - **Regras:** com mais de um filtro, a bolsa precisa atender a todos; sem filtro, lista tudo ordenado pela validade (a que vence primeiro aparece primeiro).
> - **Resultado:** somente as bolsas que atendem aos filtros. Sem resultado, a API devolve lista vazia e a tela exibe "Nenhum hemocomponente encontrado para os filtros selecionados.".
> - **Erros:** 400 quando um filtro tem valor inválido.

> **HU03 — Cadastro do Acervo de Hemocomponentes**
>
> **Como** funcionário do centro, **quero** cadastrar e manter o acervo de hemocomponentes com tipo sanguíneo válido e data de validade, **para** que o estoque só contenha bolsas utilizáveis.
>
> - **Entrega:** `GET /hemocomponentes/tipos` (catálogo dos tipos de hemocomponente, com nome e prazo de validade de referência), `POST /hemocomponentes` e `PUT /hemocomponentes/{id}` com as mesmas regras de validade.
> - **Regras:** o tipo sanguíneo precisa ser um dos oito valores ABO/Rh (A, B, AB e O, positivo ou negativo) e, quando informado, confere com o da doação; a data de validade é obrigatória e não pode ser anterior à produção; bolsa com validade anterior a hoje não pode ser cadastrada, nem ter a validade alterada para uma data vencida na edição (editar outros dados de uma bolsa já vencida continua permitido).
> - **Resultado:** o acervo só recebe bolsas com tipo sanguíneo e validade válidos, e o catálogo mostra os tipos aceitos.
> - **Erros:** 400 "Corpo da requisição inválido: confira o tipo do hemocomponente, o tipo sanguíneo (...) e as datas (AAAA-MM-DD)." para valor fora da lista, e 400 "Não é permitido cadastrar bolsas com data de validade vencida!" para validade vencida.

#### 🧪 Testes automatizados

- `HemocomponenteEstoqueServiceTest`: entrada de bolsa (código, validade vencida, validade de hoje, campos obrigatórios, doação inexistente, grupo sanguíneo divergente, código repetido), resumo do estoque por tipo sanguíneo e consultas com filtros combinados, sem resultado e sem filtro.
- `HemocomponenteControllerTest`: repasse dos filtros, 400 para filtro inválido e para validade vencida, 409 para código repetido e resumo do estoque.
- `HemocomponenteAcervoServiceTest`: catálogo de tipos e regras de validade na edição (validade vencida, anterior à produção, tipo e datas obrigatórios, bolsa já vencida sem mudar a validade e edição válida).
- `HemocomponenteAcervoControllerTest`: catálogo em `GET /hemocomponentes/tipos` e 400 com mensagem clara para tipo sanguíneo inválido no cadastro e na edição.

#### 🔀 Controle de Versão e Acompanhamento

- Commits e Pull Requests na `main`, com a esteira de CI (`build`) obrigatória antes do merge: [histórico de commits](https://github.com/brenocrruz/projeto-hemobit/commits/main).
- Issues/bug tracker do GitHub: [Ver issues](https://github.com/brenocrruz/projeto-hemobit/issues)

#### 🎥 Screencasts

- **Demonstração do sistema:** [▶️ Assistir](https://youtu.be/o-1bVjVld6Q)
- **Explicação do código:** [▶️ Assistir](https://youtu.be/RYn7iZcb-mU)

#### 🖼️ Print da tela

![Consulta do estoque com filtros e entrada de bolsa](./docs/poo/entrega-04-estoque.png)

**Documentação técnica (POO):**
- [Modelo de domínio](docs/poo/modelo-dominio.md)
- [Dados e roteiro de demonstração](docs/poo/demo-entrega-04.md)

---

## 📦 Entregas — Algoritmos e Estruturas de Dados (AED)

> As entregas abaixo são referentes à disciplina de **Algoritmos e Estruturas de Dados**. Os artefatos das demais disciplinas estão listados na seção **Disciplinas Integradas**.

### 🟢 Unidade 2 — Implementação e Integração de Algoritmos

**Data:** 26/11/2026

Esta entrega teve como objetivo dotar o sistema Rota Vital de inteligência algorítmica, implementando desde buscas e ordenações clássicas até heurísticas de roteirização e compatibilidade sanguínea, integrando todos esses algoritmos ao fluxo de atendimento do sistema.

#### 📌 Algoritmos Implementados

Conforme os requisitos da disciplina, **todos os algoritmos foram implementados manualmente em duas linguagens (C e Java)** e documentados.

**1. Algoritmos de Busca (Aula 06)**
- **Busca Sequencial:** Implementada para varredura completa de vetores.
- **Busca Binária:** Implementada para vetores ordenados, otimizando o tempo de busca.
- **Busca por Espalhamento (Hash):** Implementada com **Sondagem Linear** para tratamento de colisões.
- **Integração no Sistema:** A tabela Hash é utilizada no `SolicitacaoService` para indexar o estoque disponível e realizar a busca rápida por tipo sanguíneo no momento da requisição.

**2. Algoritmos de Ordenação (Aula 07)**
- **Bubble Sort, Selection Sort e Insertion Sort:** Implementados e testados.
- **Integração no Sistema:** O **Insertion Sort** é o coração da lógica **FEFO (First Expired, First Out)**. Ele é aplicado no `SolicitacaoService` para ordenar as bolsas compatíveis do sistema pela data de validade mais próxima, garantindo que a bolsa que vence primeiro seja alocada.

**3. Algoritmos Específicos do Sistema**
- **Compatibilidade ABO/Rh:** Implementação manual via matriz 8x8 booleana. A matriz é consultada pelo sistema para validar se o tipo sanguíneo do doador é compatível com o do receptor antes da alocação.
- **Roteirização (Vizinho Mais Próximo):** Implementação da heurística que, partindo de um ponto inicial (Hemocentro), calcula a rota de entrega escolhendo sempre o destino não visitado com a menor distância. O resultado é impresso no console durante o fluxo de atendimento para simular o despacho.

#### 🧪 Testes Automatizados (JUnit)
- Criação de testes unitários para garantir o funcionamento correto de todas as buscas, ordenações, compatibilidade sanguínea e da heurística de roteirização.
- **Integração:** Testes no `SolicitacaoService` garantem que o fluxo completo (Busca por Hash -> Filtro de Compatibilidade -> Priorização FEFO -> Rota) funcione de ponta a ponta.

#### 🔀 Estrutura de Arquivos e Tradução Comentada
Em estrita conformidade com as regras da disciplina, o código não se limitou ao Java. Foram entregues:

- **Implementações em C:** [`src/main/c/`](./src/main/c/)
- **Implementações equivalentes em Java:** [`src/main/java/com/hemobit/hemobit/aed/`](./src/main/java/com/hemobit/hemobit/aed/)
- **Tradução Comentada (C/C++ ↔ Java):** [`docs/aed/traducao/`](./docs/aed/traducao/) (Documentos explicando as diferenças de alocação de memória, ponteiros vs referências e adaptações de estruturas).
- **Análise de Complexidade:** Cada algoritmo possui sua complexidade de tempo (melhor, médio e pior caso) e espaço declarada e justificada com base no código real.

#### 🎥 Screencasts
*(Adicione aqui os links dos vídeos se houver, ou remova esta seção se não for exigido para AED)*

#### 🖼️ Print da tela
*(Se você tiver um print do console do Spring Boot mostrando a mensagem "Calculando rota de entrega...", você pode adicionar aqui, ex: `./docs/aed/evidencias/console-fefo.png`)*

---

## 📦 Entregas — Infraestrutura de Comunicação (RSD)

### 🟢 W12 · Benchmarking e painel de rede

- **Ambiente de comunicação:** `compose.yaml` com três redes (pública, aplicação e banco) e Nginx ([`infra/nginx/nginx.conf`](infra/nginx/nginx.conf)) como única entrada, seguindo a [topologia](docs/rsd/arquitetura_hemobit_gomes.pdf).
- **Telemetria:** simulador de 3 veículos (GPS + temperatura + timestamp) enviando `POST /api/v1/telemetria/leituras` através do Nginx; a ingestão valida a leitura, confere a faixa da cadeia fria e detecta lacunas de sequência.
- **Painel de monitoramento:** página `/rede` (menu *Rede e telemetria*) com latência, jitter, perda, vazão e erros 4xx/5xx em tempo real, classificação BOM/ATENÇÃO/CRÍTICO, diagnóstico interpretado e alertas de cadeia fria. Recebe os dados por WebSocket (`/ws/telemetria`), com *polling* de `GET /api/v1/rede/metricas` como reserva.
- **Degradação real de rede:** o benchmarking aplica `tc netem` (perda, atraso e jitter) no enlace Nginx → API para medir o canal em condições de 4G ruim e zona de sombra.
- **Benchmarking:** [`scripts/benchmark-rede.sh`](scripts/benchmark-rede.sh) e relatório em [docs/rsd/benchmarking.md](docs/rsd/benchmarking.md).
- **Plano de implantação/migração:** [docs/rsd/plano-implantacao.md](docs/rsd/plano-implantacao.md).

```bash
NETEM=1 ROTULO=docker-local scripts/benchmark-rede.sh http://localhost:8080
```

---

## 📦 Entregas — Infraestrutura de Software (SO)

> As entregas abaixo são referentes à disciplina de **Infraestrutura de Software**.

### 🟢 Unidade 2 Desafios PI - Parte 1 (Em Grupo) - Containerização

#### 🐳 E1 · Container Automatizado

O projeto sobe do zero com um comando (`docker compose up -d --build`), garantindo que rode igual em qualquer máquina.

- **Dockerfile multi-stage:** O primeiro estágio compila o código e roda os testes; o segundo leva apenas o artefato final (JRE Alpine) para deixar a imagem leve e segura.
- **Isolamento de Credenciais:** Uso de arquivo `.env` local para senhas e `.env.example` no repositório. O `.gitignore` impede o vazamento de segredos.
- **Banco de Dados:** Utilização de volume nomeado (`postgres_data`) para persistência e `healthcheck` para garantir que a API só suba após o banco estar pronto (usando `depends_on`).

#### ⚙️ Decisões de Arquitetura (E1)

| Decisão | Opções comuns | Justificativa |
| :--- | :--- | :--- |
| **Imagem base (build)** | `maven:3.9-eclipse-temurin-21`, `openjdk:21` | Usamos a imagem oficial do Maven com JDK 21, que já traz as ferramentas de compilação necessárias. |
| **Imagem base (runtime)** | `eclipse-temurin:21-jre-alpine`, `openjdk:21-slim` | `alpine` é menor e tem menos pacotes vulneráveis; como o build já foi feito no estágio anterior, só precisamos do JRE para rodar. |
| **Multi-stage** | Build único vs. multi-stage | Multi-stage deixa a imagem final menor (sem Maven e código-fonte) e mais segura. |
| **Dados** | Volume nomeado vs. bind mount | Volume nomeado (`postgres_data`): os dados sobrevivem ao `docker compose down` e ficam gerenciados pelo Docker. |
| **Rede** | Rede padrão do Compose vs. rede customizada | Redes customizadas seguindo a topologia de RSD: `publica` (Nginx), `aplicacao` e `banco` (ambas `internal`). Só o Nginx publica porta no host (W12, ver [plano de implantação](docs/rsd/plano-implantacao.md)). |
| **Segredos** | `.env` no repositório vs. `.env.example` + `.env` local | O `.env` real fica no `.gitignore`; o `.env.example` serve de modelo e não contém senhas. |
| **Testes no Build** | Rodar local vs. no container | Os testes rodam no estágio de build do Dockerfile. Para testes de integração, configuramos o banco H2 em memória (`application.properties` na pasta test), garantindo que os testes passem mesmo sem um PostgreSQL externo durante o build. |

#### 📸 Evidências de Execução (E1)

*Print do terminal mostrando os containers rodando (`docker compose ps`):*
![Docker Compose PS](./docs/evidencias/docker-compose-ps.png)

*Print do navegador mostrando a API respondendo:*
![API Rodando](./docs/evidencias/api-rodando.png)

#### 🤖 Uso de IA (E1)
A IA foi utilizada para rascunhar o `Dockerfile`, o `compose.yaml`, auxiliar na configuração do banco de dados H2 para os testes e na formatação deste README. Todo o código, comandos e textos gerados foram revisados, testados e validados pelo grupo antes de serem commitados.

---

### 🧪 E2 · TDD (Test-Driven Development)

#### 🗺️ Story Map (Release 1)

**Backbone (Jornada do Usuário):** Cadastrar Hospital → Gerenciar Estoque → Solicitar Hemocomponentes → Atender Solicitação → Rastrear Transporte.

**Histórias da Release 1 (quebradas em tarefas):**

**HU06 — Criação de Solicitação de Hemocomponentes**
- [x] Tarefa 1: Validar se a quantidade solicitada é maior ou igual a 1.
- [x] Tarefa 2: Validar se o hospital informado existe no banco de dados.
- [x] Tarefa 3: Gravar a solicitação com o status inicial `PENDENTE`.
- [x] Tarefa 4: Registrar a data e hora da criação no histórico.

**HU07 — Atualização do Status da Solicitação**
- [x] Tarefa 1: Permitir transição apenas de `PENDENTE` para `EM_SEPARACAO`.
- [x] Tarefa 2: Bloquear alteração de status se a solicitação já estiver `ATENDIDA` ou `CANCELADA`.
- [x] Tarefa 3: Registrar no histórico quem alterou o status e quando.

**HU03 — Cadastro do Acervo de Hemocomponentes**
- [x] Tarefa 1: Validar se o tipo sanguíneo (ABO/Rh) é válido.
- [x] Tarefa 2: Salvar a data de validade da bolsa.
- [x] Tarefa 3: Impedir o cadastro de bolsas já vencidas.

#### 🥒 Cenário de Aceitação (BDD / Gherkin) - HU06

Abaixo está o teste de aceitação escrito em Gherkin para a criação de solicitações. Ele garante que o fluxo principal e as validações de erro funcionem como o esperado.

- **Funcionalidade:** Criação de Solicitação de Hemocomponentes
  - **Como** profissional solicitante
  - **Quero** registrar uma requisição de hemocomponentes
  - **Para** dar início ao atendimento no hemocentro

- **Cenário: Solicitação criada com sucesso**
  - **Dado** que o hospital "Hospital da Restauração" está cadastrado
  - **Quando** eu solicito 2 bolsas de hemácias com prioridade URGENTE
  - **Então** a solicitação deve ser registrada com o status "PENDENTE"
  - **E** um histórico inicial deve ser gerado

- **Cenário: Tentativa de solicitar quantidade inválida**
  - **Dado** que o hospital "Hospital da Restauração" está cadastrado
  - **Quando** eu tento solicitar 0 bolsas de hemácias
  - **Então** o sistema deve recusar a solicitação
  - **E** deve exibir a mensagem "A quantidade solicitada deve ser de no mínimo 1 bolsa."

#### 🔄 Histórico Red → Green (Git)

Para comprovar a prática do TDD, utilizamos o padrão de commits:
1. `test: adiciona teste para limite maximo de 50 bolsas (RED)` - O teste falhou, pois a regra ainda não existia no código.
2. `feat: implementa limite maximo de 50 bolsas por solicitacao (GREEN)` - A regra foi implementada e o teste passou.

#### Evidência visual do ciclo TDD:

*Print do teste falhando (RED):*
![Teste Red](./docs/evidencias/teste-red.png)

*Print do teste passando (GREEN):*
![Teste Green](./docs/evidencias/teste-green.png)

#### 🚦 Testes na Esteira (GitHub Actions)

Configuramos o pipeline para rodar todos os testes a cada `push` e `pull request`. O bloqueio de merge foi ativado na branch `main`, garantindo que códigos com falhas não sejam integrados.

**1. Execução Vermelha (Pipeline barrou o merge por falha nos testes):**
![Pipeline Vermelho](./docs/evidencias/teste-pipeline-vermelho.PNG)

**2. Execução Verde (Todos os testes passaram e a esteira liberou o merge):**
![Pipeline Verde](./docs/evidencias/teste-pipeline-verde.PNG)

### 🟢 Deploy Automatizado (E3)

O projeto possui deploy contínuo configurado para a nuvem, garantindo que cada merge na branch `main` chegue ao ambiente público de forma automática e segura.

- **Ferramenta CI/CD:** GitHub Actions.
- **Provedor de Deploy:** Render (Docker).
- **Fluxo de Automação:** Push na `main` → GitHub Actions (Build + Testes) → Deploy Hook → Render.
- **Segurança de Credenciais:** A URL do Deploy Hook está protegida no *GitHub Secrets* (`RENDER_DEPLOY_HOOK_URL`) e as senhas do banco de produção estão isoladas nas variáveis de ambiente do Render.

#### 📸 Evidências do Deploy (E3)

**1. URL Pública (Sistema no ar):**
🔗 **[https://hemobit.onrender.com](https://hemobit.onrender.com)**
![URL Pública](./docs/evidencias/print-url-publica.PNG)

**2. Pipeline Vermelho (Bloqueando deploy por falha nos testes):**
*Print da esteira falhando e impedindo a publicação da imagem com erro:*
![Pipeline Vermelho](./docs/evidencias/print-pipeline-vermelho.PNG)

**3. Processo de Rollback**
Para reverter para uma versão anterior em caso de falha crítica em produção, acesse o painel do Render, navegue até a aba **Deploys**, encontre a versão estável anterior e clique em **Rollback**.

### 🟢 Unidade 2 Desafios PI - Parte 2 (Em Grupo) - Planejamento da remodelagem

Planejamento do **Hemobit** com DDD (subdomínios, bounded contexts, glossário e mapa de contextos), modelo tático do contexto core, arquitetura em três camadas, projeção com microsserviços e três cenários de carga com orçamento.

- [Documento final (PDF)](./docs/so/arquitetura/Hemobit-planejamento-remodelagem.pdf)
- [Seção A e C (domínio e camadas)](./docs/so/arquitetura/planejamento-parcial-A-C.md) · [Seção B (modelo tático)](./docs/so/arquitetura/secao-B-modelo-tatico.md) · [Seção D (microsserviços)](./docs/so/arquitetura/secao-D-microsservicos.md) · [Seção E (cenários e orçamento)](./docs/so/arquitetura/secao-E-cenarios-orcamento.md) · [Uso de IA](./docs/so/arquitetura/secao-F-uso-de-ia.md)
- [Planilha de orçamento](./docs/so/arquitetura/orcamento-hemobit.xlsx)
- ADRs: [0001 · Decomposição](./docs/so/arquitetura/adr/0001-decomposicao.md) · [0002 · Monólito modular na Parte 3](./docs/so/arquitetura/adr/0002-monolito-modular-na-parte-3.md)
- Diagramas: [`docs/so/arquitetura/diagramas`](./docs/so/arquitetura/diagramas)

### 🧭 Refatoração para DDD, camadas, TDD e SDD

Plano para a entrega de 26/11 e a entrega final de 01/12: modelagem rica do domínio, arquitetura em camadas e Clean Architecture, cobertura de testes atual e planejada, e especificações SDD.

- [Planejamento da refatoração](./docs/so/planejamento-refatoracao.md)
- [Estrutura de pacotes por contexto e regras de arquitetura (ArchUnit)](./docs/so/estrutura-implementada.md)
- [Especificações SDD](./docs/specs/README.md)
- Cobertura de testes (JaCoCo): publicada no resumo de cada execução do CI e no artefato `relatorio-jacoco`.

---

## 🤖 Uso de Inteligência Artificial

Em conformidade com as diretrizes do projeto, declaramos o uso de IA (modelos de linguagem) como ferramenta de apoio durante o desenvolvimento. A IA foi utilizada para **rascunhar e auxiliar**, mas todo o conteúdo foi rigorosamente **revisado, testado e validado** pela equipe.

### Onde a IA foi utilizada:
- **Infraestrutura (E1):** Rascunho inicial do `Dockerfile` (multi-stage) e do arquivo `compose.yaml` (configuração de healthcheck, volumes e redes).
- **TDD (E2):** Auxílio na estruturação do Story Map, escrita do cenário Gherkin (BDD) e configuração do banco H2 em memória para testes de integração.
- **CI/CD e Deploy (E3):** Estruturação do pipeline do GitHub Actions (`ci.yml`), configuração do script de deploy hook e documentação do processo de rollback.
- **Documentação:** Formatação e organização visual deste README.

### Principais Prompts Utilizados:
1. *"Como configurar um Dockerfile multi-stage para uma aplicação Spring Boot com Maven, garantindo que os testes rodem no build?"*
2. *"Qual a melhor forma de isolar credenciais de banco de dados no Docker Compose e no GitHub Actions?"*
3. *"Como configurar o banco H2 em memória para rodar testes de integração no Spring Boot sem um PostgreSQL externo?"*
4. *"Preciso simular a prática de TDD (Red -> Green) para uma regra de negócio no meu projeto. Como escrever o teste primeiro e depois o código?"*
5. *"Como criar um Deploy Hook no Render e integrá-lo ao pipeline do GitHub Actions para que o deploy só ocorra se os testes passarem?"*

**Declaração:** Todos os códigos, comandos e textos gerados com auxílio de IA foram compreendidos, executados em ambiente local e validados pela equipe antes de serem integrados à branch `main`.

## 🔗 Links Úteis

- 🐙 [Repositório GitHub](https://github.com/brenocrruz/projeto-hemobit)
- 📋 [Jira (Board do Projeto)](https://algs2.atlassian.net/jira/software/c/projects/PI3E4/boards/11/backlog)
- 🎨 [Protótipo no Figma](https://www.figma.com/design/2i20Xk8HdRaHD5qzrYGwvJ/Untitled?node-id=0-1&p=f&t=owGOIf38YrcZiYnx-0)
- 🎥 [Screencast no YouTube](https://youtu.be/DexqcjN694o)

---

## 📄 Licença

Projeto acadêmico desenvolvido para a **CESAR School** — sem fins comerciais. Uso exclusivo de **dados sintéticos**.

## Observabilidade

[Execução, métricas, logs, traces e acesso Viewer](docs/observabilidade.md) · [Relatório PDF](docs/relatorio-observabilidade.pdf) · [Evidências](docs/evidencias/observabilidade).
