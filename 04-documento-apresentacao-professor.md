# Documento de Apresentação do Projeto — MedStock UNIFAN

**Instituição:** Centro Universitário Alfredo Nasser (UNIFAN)  
**Curso:** Engenharia de Software  
**Disciplina:** Engenharia de Software II  
**Professor:** Cláudio  
**Turma:** ESN3/2026-2  
**Acadêmico:** Breno dos Santos Cambraia  
**Projeto:** MedStock UNIFAN — Sistema de Controle de Estoque de Medicamentos, Receitas e Alarmes de Doses

---

## 1. Visão Geral do Sistema

O **MedStock UNIFAN** é uma aplicação completa desenvolvida em **Java 17+** (com servidor HTTP/REST embutido via `com.sun.net.httpserver.HttpServer`, sem dependência de frameworks pesados) integrada a uma interface Web responsiva em **HTML5, CSS3 e JavaScript**.

O sistema foi projetado para resolver o ciclo real de controle de medicamentos em ambiente clínico/farmacêutico e domiciliar:
1. **Gestão de Estoque e Lotes:** controle de quantidade atual, estoque mínimo de segurança, lote, código de barras (EAN), localização física, controle especial (tarja/retenção) e validade.
2. **Rastreabilidade e Auditoria:** toda entrada, saída, ajuste de inventário ou descarte por vencimento gera um registro auditável com saldo anterior, saldo posterior, data/hora e usuário responsável.
3. **Prescrição e Dispensação Integrada:** médicos emitem receitas vinculadas ao paciente e medicamento; ao dispensar a receita na farmácia, o sistema realiza automaticamente a baixa no estoque e valida se há saldo suficiente.
4. **Alarmes de Horários de Doses:** pacientes visualizam seu cronograma diário de horários, criam lembretes e confirmam a tomada das doses do dia.

---

## 2. Atendimento às Etapas do Trabalho (Plano da Disciplina)

| Etapa do Roteiro | O que foi implementado no projeto | Evidência no Repositório |
| :--- | :--- | :--- |
| **1. Configuração do ambiente e versionamento** | Projeto estruturado no padrão **Maven + IntelliJ IDEA** (Java 17), `.gitignore` configurado e repositório Git inicializado com commits organizados. | `pom.xml`, `.gitignore`, `docs/03-guia-github-intellij.md` |
| **2. Planejamento de sprints / iterações** | Escopo dividido em **4 Sprints**, **9 User Stories**, requisitos `RF01–RF12` / `RNF01–RNF08` e **12 Tickets** (`#TK-01` a `#TK-12`) atribuídos no Taiga. | `docs/00-requisitos-sistema.md`, `docs/01-planejamento-sprints-taiga.md` |
| **3. Protótipo de interface** | Wireframes das telas principais desenhados no Draw.io e interface funcional navegável cobrindo **Login**, **Painel**, **Medicamentos**, **Movimentações**, **Receitas** e **Alarmes**. | `docs/06-prototipo-wireframes.md`, `src/main/resources/web/` |
| **4. Implementação, UML, Testes e Documentação** | Camadas Java refatoradas sob Clean Code + JavaDoc/Doxygen, diagramas UML Draw.io + imagens PNG/SVG, `DOCUMENTACAO.md`, suíte JUnit 5 (unitários + integração) com JaCoCo (>80%), slides e PDF do Classroom. | `src/main/java/...`, `src/test/java/...`, `DOCUMENTACAO.md`, `SLIDES-APRESENTACAO.html` |

---

## 3. Arquitetura e Componentes Implementados

O backend segue uma **arquitetura em camadas** orientada a objetos:

### 3.1 Camada de Domínio (`br.edu.unifan.medstock.model`)
- `PerfilUsuario` (Enum): define os perfis `ADMIN_FARMACIA`, `MEDICO` e `PACIENTE`.
- `Usuario`: armazena dados cadastrais, e-mail institucional, senha, perfil e registro profissional (`CRF`/`CRM`).
- `Medicamento`: encapsula código EAN, nome, princípio ativo, categoria, dosagem, fabricante, lote, data de validade, saldo atual, estoque mínimo, unidade de medida, localização e flag `controlado`. Contém regras de domínio `isEstoqueBaixo()`, `isProximoVencimento(int dias)` e `isVencido()`.
- `TipoMovimentacao` (Enum): `ENTRADA`, `SAIDA`, `AJUSTE`, `DESCARTE_VENCIDO`.
- `MovimentacaoEstoque`: registro histórico imutável contendo `saldoAnterior`, `saldoPosterior`, observação, timestamp e operador.
- `Receita`: vincula médico, paciente, medicamento, quantidade prescrita, posologia, validade e status (`PENDENTE`, `DISPENSADA`, `CANCELADA`).
- `AlarmeDose`: armazena horário da dose, instrução de uso, status ativo e registro `tomadoHoje` / `ultimaConfirmacao`.

### 3.2 Camada de Persistência (`br.edu.unifan.medstock.repository` e `database/`)
- `database/schema.sql`: modelo relacional completo com chaves primárias, chaves estrangeiras (`FOREIGN KEY`), restrições de integridade (`CHECK (quantidade_atual >= 0)`, `UNIQUE`) e dados iniciais (`INSERT`).
- `MedStockRepository`: gerencia carregamento e salvamento em disco (`data/medstock-db.json`) de forma thread-safe, além de operar em memória durante testes unitários isolados.

### 3.3 Camada de Regras de Negócio (`br.edu.unifan.medstock.service`)
- `AuthService`: autenticação de usuários por e-mail e senha.
- `EstoqueService`:
  - Cadastro de medicamento com validação de campos obrigatórios e geração automática de movimentação inicial.
  - Movimentação de estoque com **bloqueio de saldo negativo** (lança `IllegalStateException` se a saída exceder o disponível).
  - Listagem de alertas de **estoque baixo** e **vencimento próximo** (janela de 60 dias).
- `ReceitaService`: emissão de receitas e dispensação integrada (chama `EstoqueService.movimentarEstoque` automaticamente e altera o status para `DISPENSADA`).
- `AlarmeService`: criação, remoção e alternância de confirmação diária das doses do paciente.

### 3.4 Camada Web / API REST (`br.edu.unifan.medstock.server`)
- `Main.java`: inicializa o `HttpServer` nativo do Java na porta `8080` e abre o navegador.
- `ApiController`: expõe os endpoints REST (`/api/auth/login`, `/api/dashboard`, `/api/usuarios`, `/api/medicamentos`, `/api/movimentacoes`, `/api/receitas`, `/api/alarmes`) e serve os arquivos estáticos da interface Web.
- `JsonUtil`: parser e serializador JSON em Java puro (sem bibliotecas externas).

### 3.5 Testes Automatizados e Cobertura (`src/test/java/br/edu/unifan/medstock/`)
Suíte JUnit 5 (8 classes de teste unitário e de integração HTTP) com relatório de cobertura **JaCoCo (>80%)** configurado no `pom.xml`:
1. `MedicamentoTest`, `AuthServiceTest`, `EstoqueServiceTest`: cadastro, movimentações (`ENTRADA`, `SAIDA`, `AJUSTE`, `DESCARTE_VENCIDO`), bloqueio de saldo negativo e alertas de mínimo/validade.
2. `ReceitaServiceTest` e `AlarmeServiceTest`: emissão, baixa automática na dispensação e confirmação diária de doses.
3. `MedStockRepositoryTest` e `JsonUtilTest`: persistência JSON em disco (`@TempDir`) e parser/serializador.
4. `ApiControllerIntegrationTest`: testes HTTP reais em todos os endpoints REST e arquivos estáticos.

---

## 4. Telas do Sistema e Funcionalidades Visuais

1. **Tela de Login:** autenticação tradicional por e-mail/senha e botões de acesso rápido para demonstração dos 3 perfis (`Farmacêutico`, `Médico`, `Paciente`).
2. **Painel Geral (Dashboard):**
   - Cards de KPIs (itens cadastrados, unidades totais, alertas de estoque baixo, vencimentos próximos, receitas pendentes e alarmes ativos).
   - Barras visuais comparando o saldo atual com o estoque mínimo de cada medicamento.
   - Painel de Alertas Prioritários com botão de reposição rápida (`+ Repor 30`).
   - Tabela das últimas movimentações.
3. **Medicamentos & Estoque:** busca instantânea (por nome, princípio ativo, código EAN ou lote), filtro por categoria, filtro "Somente Alertas", cadastro em modal e botões rápidos (`+10`, `-5`, `Excluir`).
4. **Movimentações & Auditoria:** formulário de entrada/saída/ajuste/descarte e tabela completa com trilha `Saldo Anterior -> Saldo Posterior`.
5. **Receitas Médicas:** formulário para o médico prescrever e botão **Dispensar & Baixar Estoque** para o farmacêutico.
6. **Alarmes de Doses:** cronograma ordenado por horário com confirmação de dose tomada no dia e cadastro de novos lembretes.

---

## 5. Roteiro Sugerido para Apresentação ao Professor (5 minutos)

1. **Introdução (30s):** Apresente o objetivo do projeto (atender ao plano da disciplina com controle de estoque de medicamentos, receitas e alarmes) e mostre a organização das pastas no GitHub / IntelliJ e a documentação das Sprints (`docs/01-planejamento-sprints-taiga.md`).
2. **Arquitetura e Banco (1 min):** Mostre os diagramas UML/DER em `docs/02-diagramas-arquitetura.md` e o script SQL em `database/schema.sql`, explicando a separação em `model`, `repository`, `service` e `server`.
3. **Demonstração ao Vivo (2 min 30s):**
   - Na tela de login, entre como **Farmacêutico / Estoque** e mostre os alertas críticos no Painel Geral (ex.: *Losartana* e *Insulina* abaixo do mínimo).
   - Vá em **Medicamentos & Estoque**, faça uma pesquisa ou cadastre um novo medicamento e teste `+10` / `-5`.
   - Vá em **Receitas Médicas**, clique em **Dispensar & Baixar Estoque** na receita `REC-2026-001` (*Amoxicilina 500mg*) e mostre em **Movimentações** que a saída foi auditada automaticamente.
   - Clique em **Trocar Perfil / Sair**, entre como **Paciente** e demonstre a aba **Alarmes de Doses** marcando uma dose como tomada.
4. **Qualidade e Testes (1 min):** Mostre a classe `EstoqueServiceTest.java` explicando os cenários críticos testados (como o bloqueio de estoque negativo) e encerre mostrando o repositório GitHub.
