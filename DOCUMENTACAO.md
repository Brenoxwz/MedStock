# DOCUMENTAÇÃO TÉCNICA E DO USUÁRIO — MedStock UNIFAN

**Instituição:** Centro Universitário Alfredo Nasser (UNIFAN)  
**Curso:** Engenharia de Software | **Disciplina:** Engenharia de Software II  
**Professor:** Cláudio | **Turma:** ESN3/2026-2  
**Acadêmico / Responsável:** Breno dos Santos Cambraia  
**Versão:** `v1.0`

---

## Sumário
1. [Visão Geral do Sistema](#1-visão-geral-do-sistema)
2. [Requisitos Funcionais e Não Funcionais](#2-requisitos-funcionais-e-não-funcionais)
3. [Arquitetura, Diagramas UML e Banco de Dados](#3-arquitetura-diagramas-uml-e-banco-de-dados)
4. [Manual do Desenvolvedor](#4-manual-do-desenvolvedor)
5. [Manual do Usuário](#5-manual-do-usuário)
6. [Referência da API REST](#6-referência-da-api-rest)
7. [Testes Automatizados, Cobertura (JaCoCo) e Clean Code](#7-testes-automatizados-cobertura-jacoco-e-clean-code)
8. [Gestão de Sprints, Tickets e Entrega Final](#8-gestão-de-sprints-tickets-e-entrega-final)

---

## 1. Visão Geral do Sistema

O **MedStock UNIFAN** é um sistema completo de controle de estoque de medicamentos, prescrição/dispensação de receitas médicas e alarmes de horários de doses, desenvolvido em **Java 17+** (com servidor HTTP/REST embutido via `com.sun.net.httpserver.HttpServer`) integrado a uma interface Web responsiva em **HTML5, CSS3 e JavaScript** (com suporte automático a **Modo Demo Offline** via `localStorage`).

Principais módulos:
- **Gestão de Estoque & Lotes:** cadastro com código de barras (EAN), princípio ativo, categoria, dosagem, fabricante, lote, validade, localização física, estoque mínimo e flag de medicamento controlado.
- **Alertas Inteligentes:** sinalização automática de itens com saldo menor ou igual ao estoque mínimo e vencimento em até 60 dias.
- **Auditoria de Movimentações:** registro de `ENTRADA`, `SAIDA`, `AJUSTE` e `DESCARTE_VENCIDO` com saldo anterior, saldo posterior, operador e carimbo temporal ISO-8601.
- **Receitas Médicas Integradas:** médicos emitem prescrições; farmacêuticos realizam a dispensação com **baixa automática no estoque** e bloqueio de saldo insuficiente.
- **Alarmes de Doses:** pacientes cadastram horários de uso diário e confirmam doses tomadas.

---

## 2. Requisitos Funcionais e Não Funcionais

A especificação completa e a matriz de rastreabilidade encontram-se em [`docs/00-requisitos-sistema.md`](docs/00-requisitos-sistema.md):
- **Requisitos Funcionais (`RF01` a `RF12`):** autenticação multi-perfil, acesso rápido demo, dashboard de KPIs, CRUD de medicamentos, movimentações com bloqueio de saldo negativo, alertas de estoque/validade, emissão/dispensação de receitas e alarmes de doses.
- **Requisitos Não Funcionais (`RNF01` a `RNF08`):** Java 17+, arquitetura em camadas, persistência JSON thread-safe + DDL SQL (`database/schema.sql`), modo offline, cobertura JUnit 5 > 80% com JaCoCo, JavaDoc/Doxygen e interface responsiva.

---

## 3. Arquitetura, Diagramas UML e Banco de Dados

### 3.1 Estrutura de Pacotes (`src/main/java/br/edu/unifan/medstock/`)
- `Main.java` — inicialização do repositório, rotas REST e `HttpServer` na porta `8080`.
- `model/` — `Usuario`, `PerfilUsuario`, `Medicamento`, `TipoMovimentacao`, `MovimentacaoEstoque`, `Receita`, `AlarmeDose`.
- `repository/` — `MedStockRepository` (persistência thread-safe em `data/medstock-db.json` e modo em memória para testes).
- `service/` — `AuthService`, `EstoqueService`, `ReceitaService`, `AlarmeService`.
- `server/` — `ApiController` (REST + arquivos estáticos) e `JsonUtil` (serializador e parser JSON em Java puro).

### 3.2 Diagramas UML e Protótipos
- **Caso de Uso (UML):** [`docs/diagramas/caso-de-uso.drawio`](docs/diagramas/caso-de-uso.drawio) | [`caso-de-uso.svg`](docs/diagramas/caso-de-uso.svg) | [`caso-de-uso.png`](docs/diagramas/caso-de-uso.png)
- **Diagrama de Classes (UML):** [`docs/diagramas/diagrama-de-classes.drawio`](docs/diagramas/diagrama-de-classes.drawio) | [`diagrama-de-classes.svg`](docs/diagramas/diagrama-de-classes.svg) | [`diagrama-de-classes.png`](docs/diagramas/diagrama-de-classes.png)
- **Wireframes (Protótipo de Interface):** [`docs/06-prototipo-wireframes.md`](docs/06-prototipo-wireframes.md) e [`docs/diagramas/wireframes-telas.drawio`](docs/diagramas/wireframes-telas.drawio)
- **DER e Diagrama de Sequência:** [`docs/02-diagramas-arquitetura.md`](docs/02-diagramas-arquitetura.md)
- **Esquema Relacional SQL:** [`database/schema.sql`](database/schema.sql)

---

## 4. Manual do Desenvolvedor

### 4.1 Pré-requisitos
- **Java JDK 17+** (ex.: Eclipse Temurin 17 ou 21 LTS com `JAVA_HOME` configurado)
- **Apache Maven 3.9+** (ou o Maven embutido no IntelliJ IDEA)
- **IntelliJ IDEA Community Edition** (recomendado)
- **Git** para controle de versão e criação da tag `v1.0`
- *(Opcional)* **Node.js 18+** para visualização alternativa via `preview/server.js` e **Doxygen** para gerar HTML a partir do `Doxyfile`.

### 4.2 Como Abrir e Executar no IntelliJ IDEA
1. Abra o IntelliJ IDEA e clique em **Open**, selecionando a pasta raiz do projeto (`medstock-unifan-projeto`).
2. Aguarde a importação automática do `pom.xml`.
3. Para iniciar o sistema: abra `src/main/java/br/edu/unifan/medstock/Main.java` e clique em **Run ▶**.
4. Acesse `http://localhost:8080` no navegador.

### 4.3 Como Compilar, Testar e Gerar Relatórios via Terminal
```bash
# 1. Executar todos os testes unitários e de integração (gera relatório JaCoCo em target/site/jacoco/index.html)
mvn test

# 2. Validar cobertura mínima (>80%) e empacotar o projeto
mvn verify

# 3. Gerar documentação JavaDoc (target/site/apidocs/index.html)
mvn javadoc:javadoc

# 4. (Opcional) Gerar documentação via Doxygen (docs/doxygen/html/index.html)
doxygen Doxyfile

# 5. Executar a aplicação via Maven
mvn compile exec:java -Dexec.mainClass="br.edu.unifan.medstock.Main"
```

No Windows sem Maven no PATH, é possível compilar e rodar diretamente com JDK 17+ usando:
```bat
scripts\run-java.bat
```

### 4.4 Modos Alternativos de Execução
- **Preview Node.js:** `node preview/server.js` (ou `scripts\run-preview.bat`) utilizando o mesmo `data/medstock-db.json`.
- **Modo Offline (Sem Servidor):** abra `src/main/resources/web/index.html` ou `medstock-unifan-standalone.html` diretamente no navegador (persistência automática em `localStorage`).

---

## 5. Manual do Usuário

### 5.1 Acesso ao Sistema (Login)
Na tela inicial, informe e-mail e senha ou utilize os botões de **Acesso Rápido**:

| Perfil | E-mail | Senha | Permissões e Uso Principal |
| :--- | :--- | :--- | :--- |
| **Farmacêutico / Estoque** | `farmacia@unifan.edu.br` | `123456` | Dashboard completo, cadastro/edição de medicamentos, entradas/saídas/ajustes, reposição rápida e dispensação de receitas. |
| **Médico Prescritor** | `medico@unifan.edu.br` | `123456` | Consulta de disponibilidade de estoque e emissão de novas receitas médicas. |
| **Paciente** | `paciente@unifan.edu.br` | `123456` | Visualização de suas receitas e gerenciamento/confirmação diária de alarmes de doses. |

### 5.2 Fluxo do Farmacêutico
1. **Painel Geral:** acompanhe os KPIs no topo, barras comparativas de saldo vs. estoque mínimo e a caixa de **Alertas Prioritários**. Clique em **+ Repor 30** para repor rapidamente um item crítico.
2. **Medicamentos & Estoque:** use a barra de pesquisa (nome, princípio ativo, EAN ou lote), filtre por categoria ou marque **Somente Alertas**. Clique em **+ Novo Medicamento** para cadastrar um lote ou use os botões rápidos `+10`, `-5` e `Excluir`.
3. **Movimentações & Auditoria:** registre operações de `ENTRADA`, `SAIDA`, `AJUSTE` ou `DESCARTE_VENCIDO` informando a quantidade e observação. O sistema bloqueia saídas maiores que o saldo disponível.
4. **Receitas Médicas:** localize receitas com status `PENDENTE` e clique em **Dispensar & Baixar Estoque** para entregar ao paciente e debitar automaticamente do estoque.

### 5.3 Fluxo do Médico
1. Acesse a aba **Receitas Médicas**.
2. Selecione o paciente, o medicamento, informe a quantidade prescrita, a posologia e os dias de validade.
3. Clique em **Emitir Receita Médica** — a receita será gerada com código `REC-2026-XXX` e ficará disponível para dispensação na farmácia.

### 5.4 Fluxo do Paciente
1. Acesse a aba **Alarmes de Doses**.
2. Preencha medicamento, horário (`HH:MM`) e instrução de dosagem para criar um novo lembrete.
3. Nos cartões ordenados por horário, clique em **Confirmar Dose** para marcar a tomada do dia (o sistema registra data e hora da confirmação).

---

## 6. Referência da API REST

| Método | Rota | Corpo / Parâmetros | Resposta |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | `{ email, senha }` | `200 { usuario }` ou `401 { erro }` |
| `GET` | `/api/dashboard` | — | `200 { totalMedicamentos, totalUnidades, alertasEstoqueBaixo, alertasValidade, receitasPendentes, alarmesAtivos }` |
| `GET` | `/api/usuarios` | — | `200 { usuarios }` |
| `GET` | `/api/medicamentos` | — | `200 { medicamentos }` |
| `POST` | `/api/medicamentos` | Campos de `Medicamento` + `usuarioId` | `201 { medicamento }` |
| `DELETE` | `/api/medicamentos/{id}` | ID na URL | `200 { removido: true }` |
| `GET` | `/api/movimentacoes` | — | `200 { movimentacoes }` |
| `POST` | `/api/movimentacoes` | `{ medicamentoId, tipo, quantidade, observacao, usuarioId }` | `201 { movimentacao }` ou `400 { erro }` |
| `GET` | `/api/receitas` | — | `200 { receitas }` |
| `POST` | `/api/receitas` | `{ medicoId, pacienteId, medicamentoId, quantidadePrescrita, posologia, diasValidade }` | `201 { receita }` |
| `POST` | `/api/receitas/{id}/dispensar` | `{ usuarioId }` | `200 { receita }` |
| `GET` | `/api/alarmes` | — | `200 { alarmes }` |
| `POST` | `/api/alarmes` | `{ pacienteId, medicamentoId, horario, dosagemInstrucao }` | `201 { alarme }` |
| `POST` | `/api/alarmes/{id}/toggle` | `{}` | `200 { alarme }` |
| `DELETE` | `/api/alarmes/{id}` | ID na URL | `200 { removido: true }` |

---

## 7. Testes Automatizados, Cobertura (JaCoCo) e Clean Code

A suíte **JUnit 5** em `src/test/java/br/edu/unifan/medstock/` cobre testes unitários e de integração HTTP ponta a ponta:
- `MedicamentoTest.java` — alertas de estoque mínimo, proximidade de vencimento, vencidos e datas inválidas.
- `AuthServiceTest.java` — login válido, e-mail case-insensitive e bloqueio de credenciais inválidas.
- `EstoqueServiceTest.java` — cadastro, validação de entradas inválidas, `ENTRADA`/`SAIDA`/`AJUSTE`/`DESCARTE_VENCIDO`, bloqueio de saldo negativo e alertas.
- `ReceitaServiceTest.java` — emissão sequencial, validações de vínculo e bloqueio de dupla dispensação.
- `AlarmeServiceTest.java` — criação, alternância de confirmação diária e remoção.
- `MedStockRepositoryTest.java` — persistência e recarga real em arquivo JSON (`@TempDir`).
- `JsonUtilTest.java` — serialização e parsing de estruturas aninhadas e escapes.
- `ApiControllerIntegrationTest.java` — servidor HTTP real em porta efêmera testando todos os endpoints REST e arquivos estáticos.

O plugin **JaCoCo** está configurado no `pom.xml` para gerar o relatório em `target/site/jacoco/index.html` e exigir cobertura de linhas **≥ 80%** na fase `mvn verify`. O registro das revisões de código e refatorações encontra-se em [`docs/05-revisao-codigo-clean-code.md`](docs/05-revisao-codigo-clean-code.md).

---

## 8. Gestão de Sprints, Tickets e Entrega Final

- **Backlog, Distribuição e Tickets (`#TK-01` a `#TK-12`):** [`docs/01-planejamento-sprints-taiga.md`](docs/01-planejamento-sprints-taiga.md)
- **Entrega Classroom (PDF — RF, RNF, UML e Tickets):** [`docs/ENTREGA-CLASSROOM-UML-REQUISITOS.pdf`](docs/ENTREGA-CLASSROOM-UML-REQUISITOS.pdf)
- **Slides de Apresentação:** [`SLIDES-APRESENTACAO.html`](SLIDES-APRESENTACAO.html)
- **Dossiê de Apresentação ao Professor:** [`APRESENTACAO-PROFESSOR.html`](APRESENTACAO-PROFESSOR.html)
- **Release GitHub (`v1.0`):** após os commits finais no repositório, criar e enviar a tag oficial:
  ```bash
  git tag -a v1.0 -m "Entrega final MedStock UNIFAN v1.0 - Engenharia de Software II"
  git push origin v1.0
  ```

