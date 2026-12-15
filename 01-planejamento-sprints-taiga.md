# Planejamento de Sprints, Distribuição de Tarefas e Tickets (Taiga / Kanban / Scrum)

**Instituição:** Centro Universitário Alfredo Nasser (UNIFAN)  
**Curso:** Engenharia de Software | **Disciplina:** Engenharia de Software II  
**Professor:** Cláudio | **Turma:** ESN3/2026-2  
**Equipe / Responsável:** Breno dos Santos Cambraia  
**Projeto:** MedStock UNIFAN — Sistema de Controle de Estoque de Medicamentos, Receitas e Doses

---

## 1. Cronograma Macro das Etapas (Plano da Disciplina)

| Etapa | Descrição | Entregável Esperado | Status |
| :--- | :--- | :--- | :--- |
| **1. Configuração do ambiente e versionamento** | Configurar IntelliJ IDEA, JDK 17+, Maven e repositório GitHub com `.gitignore` | Repositório criado com estrutura base Java e primeiro commit | Concluído |
| **2. Planejamento de sprints / iterações** | Cadastrar projeto no Taiga, definir RF/RNF, distribuir tarefas e gerar tickets no Kanban/Backlog com prazos definidos | Backlog estruturado em Sprints, User Stories e Tickets (`#TK-01` a `#TK-12`) | Concluído |
| **3. Protótipo de interface** | Desenhar esboços das telas principais (Login, Painel de Controle, Listagem de Medicamentos, Receitas, Alarmes) | Wireframes/Mockups em `docs/diagramas/` e interface funcional em `src/main/resources/web/` | Concluído |
| **4. Implementação do código, testes e entrega** | Desenvolver regras de negócio em Java, banco SQL/JSON, revisão Clean Code, testes JUnit (>80% JaCoCo), `DOCUMENTACAO.md`, slides e tag `v1.0` | Código funcional, relatório de cobertura, manuais e apresentação final | Concluído |

---

## 2. Distribuição de Tarefas por Componente da Equipe (Roteiro — Item 7.1)

| Integrante | Papel na Equipe | Sprints / Módulos Sob Responsabilidade | Tickets Atribuídos |
| :--- | :--- | :--- | :--- |
| **Breno dos Santos Cambraia** | Arquiteto, Desenvolvedor Full-Stack Java/Web, QA e Documentação | **Sprint 1** (Setup, Requisitos, UML, Banco), **Sprint 2** (Estoque, Lotes, Auditoria), **Sprint 3** (Receitas, Alarmes, Wireframes & UI), **Sprint 4** (JUnit 5, JaCoCo >80%, Clean Code, `DOCUMENTACAO.md`, Slides e Tag `v1.0`) | `#TK-01` a `#TK-12` |

---

## 3. Tickets Gerados para o Quadro Kanban / Taiga (Roteiro — Item 7.1.2)

### Sprint 1 — Ambiente, Requisitos, Modelagem UML e Fundação (03/11/2026 – 09/11/2026)

| Ticket | Título da Tarefa | Responsável | Prioridade | Estimativa | Status | Critério de Aceite / Commit Esperado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **#TK-01** | Configurar projeto Maven + JDK 17 no IntelliJ e repositório GitHub | Breno dos Santos Cambraia | Alta | 2 pts | Done | `pom.xml`, `.gitignore` e pacotes base compilando (`chore: setup inicial maven e java 17`) |
| **#TK-02** | Definir Requisitos Funcionais (`RF01–RF12`) e Não Funcionais (`RNF01–RNF08`) | Breno dos Santos Cambraia | Alta | 3 pts | Done | `docs/00-requisitos-sistema.md` com matriz de rastreabilidade (`docs: especifica RF e RNF`) |
| **#TK-03** | Elaborar Diagramas UML de Caso de Uso e Classes no Draw.io + exportar imagens | Breno dos Santos Cambraia | Alta | 3 pts | Done | `.drawio`, `.svg` e `.png` em `docs/diagramas/` e `docs/02-diagramas-arquitetura.md` (`docs: adiciona diagramas UML drawio`) |
| **#TK-04** | Modelar Banco de Dados Relacional (`schema.sql`) e Persistência JSON (`MedStockRepository`) | Breno dos Santos Cambraia | Alta | 5 pts | Done | Tabelas, FKs, `CHECK` constraints e persistência thread-safe validada (`feat: cria schema sql e repositorio json`) |

### Sprint 2 — Protótipo de Interface, Autenticação e Controle de Estoque (10/11/2026 – 14/11/2026)

| Ticket | Título da Tarefa | Responsável | Prioridade | Estimativa | Status | Critério de Aceite / Commit Esperado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **#TK-05** | Desenhar wireframes/mockups das telas principais e implementar Login multi-perfil | Breno dos Santos Cambraia | Alta | 3 pts | Done | Wireframes em `docs/06-prototipo-wireframes.md` e login para `ADMIN_FARMACIA`, `MEDICO` e `PACIENTE` (`feat: prototipo e autenticacao por perfil`) |
| **#TK-06** | Implementar cadastro, busca e alertas de estoque mínimo e validade (60 dias) | Breno dos Santos Cambraia | Alta | 5 pts | Done | `Medicamento` + `EstoqueService` exibindo alertas no Dashboard e listagem (`feat: cadastro de medicamentos e alertas`) |
| **#TK-07** | Implementar movimentações (`ENTRADA`, `SAIDA`, `AJUSTE`, `DESCARTE_VENCIDO`) com bloqueio de saldo negativo | Breno dos Santos Cambraia | Crítica | 5 pts | Done | Saldo auditado (`saldoAnterior`/`saldoPosterior`) e exceção ao tentar saída maior que disponível (`feat: auditoria e bloqueio de saldo negativo`) |

### Sprint 3 — Receitas Médicas, Alarmes de Doses e Interface Web Completa (15/11/2026 – 19/11/2026)

| Ticket | Título da Tarefa | Responsável | Prioridade | Estimativa | Status | Critério de Aceite / Commit Esperado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **#TK-08** | Implementar emissão médica e dispensação integrada de receitas com baixa automática | Breno dos Santos Cambraia | Crítica | 5 pts | Done | Receita muda de `PENDENTE` para `DISPENSADA` baixando estoque automaticamente (`feat: emissao e dispensacao de receitas`) |
| **#TK-09** | Implementar alarmes de horários de doses e confirmação diária do paciente | Breno dos Santos Cambraia | Média | 3 pts | Done | Criação, remoção e toggle `tomadoHoje` com timestamp em `AlarmeService` (`feat: alarmes e confirmacao de doses`) |

### Sprint 4 — Testes (>80%), Revisão Clean Code, Documentação e Entrega `v1.0` (20/11/2026 – 24/11/2026)

| Ticket | Título da Tarefa | Responsável | Prioridade | Estimativa | Status | Critério de Aceite / Commit Esperado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **#TK-10** | Escrever testes unitários e de integração HTTP (JUnit 5) com relatório JaCoCo > 80% | Breno dos Santos Cambraia | Crítica | 5 pts | Done | `mvn verify` com cobertura > 80% e integração REST validada (`test: suite junit 5 e jacoco >80%`) |
| **#TK-11** | Revisar código sob Clean Code, completar JavaDoc/Doxygen e redigir `DOCUMENTACAO.md` | Breno dos Santos Cambraia | Alta | 5 pts | Done | `DOCUMENTACAO.md`, manuais do dev/usuário, `docs/05-revisao-codigo-clean-code.md` e JavaDoc (`docs: documentacao tecnica, usuario e clean code`) |
| **#TK-12** | Preparar slides de apresentação, PDF do Classroom, live demo e tag `v1.0` | Breno dos Santos Cambraia | Alta | 3 pts | Done | `SLIDES-APRESENTACAO.html`, `ENTREGA-CLASSROOM-UML-REQUISITOS.pdf` e release `v1.0` (`chore: entrega final e tag v1.0`) |

---

## 4. User Stories Detalhadas para Importação no Taiga

- **US-01 | Setup do Projeto Java + Repositório GitHub** (`#TK-01`)  
  *Como desenvolvedor, quero a estrutura Maven e o repositório GitHub configurados para compilar e versionar o projeto com commits frequentes.*
- **US-02 | Modelagem do Banco de Dados e Persistência** (`#TK-04`)  
  *Como arquiteto, quero o esquema SQL (`database/schema.sql`) e o repositório JSON sincronizados para garantir integridade referencial.*
- **US-03 | Tela de Login e Perfis de Acesso** (`#TK-05`)  
  *Como usuário (Farmacêutico, Médico ou Paciente), quero autenticar-me com meu perfil para visualizar as funcionalidades específicas da minha função.*
- **US-04 | Cadastro e Listagem de Medicamentos** (`#TK-06`)  
  *Como farmacêutico, quero cadastrar e pesquisar medicamentos por nome, princípio ativo, EAN e lote para localizar rapidamente qualquer item.*
- **US-05 | Registro de Entradas, Saídas e Auditoria** (`#TK-07`)  
  *Como farmacêutico, quero registrar movimentações com bloqueio de estoque negativo para manter rastreabilidade total de saldos.*
- **US-06 | Alertas de Estoque Crítico e Validade** (`#TK-06`)  
  *Como farmacêutico, quero alertas automáticos de estoque baixo e validade em 60 dias para evitar rupturas e perdas.*
- **US-07 | Emissão e Dispensação Integrada de Receitas** (`#TK-08`)  
  *Como médico e farmacêutico, quero emitir receitas e dispensá-las com baixa automática no estoque.*
- **US-08 | Alarmes e Horários de Doses do Paciente** (`#TK-09`)  
  *Como paciente, quero gerenciar meus horários de medicação e confirmar as doses tomadas no dia.*
- **US-09 | Qualidade, Cobertura de Testes (>80%) e Entrega Final** (`#TK-10`, `#TK-11`, `#TK-12`)  
  *Como equipe, queremos garantir testes unitários e de integração automatizados, documentação completa e apresentação estruturada na tag `v1.0`.*
