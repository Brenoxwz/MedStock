# Especificação de Requisitos do Sistema — MedStock UNIFAN

**Instituição:** Centro Universitário Alfredo Nasser (UNIFAN)  
**Curso:** Engenharia de Software | **Disciplina:** Engenharia de Software II  
**Professor:** Cláudio | **Turma:** ESN3/2026-2  
**Acadêmico:** Breno dos Santos Cambraia  
**Data de Referência:** 03/11/2026 (Roteiro de Aula) / 24/11/2026 (Entrega)

---

## 1. Requisitos Funcionais (RF)

| Código | Requisito Funcional | Prioridade | Perfil(is) | Critério de Aceite |
| :--- | :--- | :--- | :--- | :--- |
| **RF01** | **Autenticação por Perfil de Acesso** | Alta | Todos | O sistema deve autenticar usuário via e-mail e senha (`POST /api/auth/login`) nos perfis `ADMIN_FARMACIA`, `MEDICO` e `PACIENTE`, exibindo apenas as ações pertinentes ao perfil. |
| **RF02** | **Acesso Rápido de Demonstração** | Média | Todos | A tela de login deve disponibilizar botões de acesso rápido para os três perfis acadêmicos (`farmacia@unifan.edu.br`, `medico@unifan.edu.br`, `paciente@unifan.edu.br`). |
| **RF03** | **Painel Geral (Dashboard de KPIs)** | Alta | Farmacêutico, Médico, Paciente | Exibir indicadores consolidados (`GET /api/dashboard`): total de medicamentos, unidades totais, alertas de estoque baixo, vencimentos próximos, receitas pendentes e alarmes ativos. |
| **RF04** | **Cadastro de Medicamentos** | Alta | Farmacêutico | Permitir cadastrar medicamento (`POST /api/medicamentos`) com código de barras (EAN), nome, princípio ativo, categoria, dosagem, fabricante, lote, validade, quantidade inicial, estoque mínimo, unidade, localização e flag `controlado`. |
| **RF05** | **Consulta, Busca e Remoção de Medicamentos** | Alta | Farmacêutico, Médico | Permitir listar (`GET /api/medicamentos`), buscar por nome/princípio ativo/EAN/lote, filtrar por categoria ou apenas alertas, e remover item do catálogo (`DELETE /api/medicamentos/{id}`). |
| **RF06** | **Movimentação de Estoque (`ENTRADA`, `SAIDA`, `AJUSTE`, `DESCARTE_VENCIDO`)** | Alta | Farmacêutico | Registrar operações de estoque (`POST /api/movimentacoes`) atualizando o saldo atual e gerando registro auditável com `saldoAnterior`, `saldoPosterior`, observação, usuário e data/hora. |
| **RF07** | **Bloqueio de Saldo Negativo** | Alta | Farmacêutico | Impedir qualquer operação de `SAIDA` ou `DESCARTE_VENCIDO` cujo quantitativo exceda `quantidadeAtual`, retornando erro de negócio (`HTTP 400`). |
| **RF08** | **Alertas de Estoque Crítico e Validade Próxima** | Alta | Farmacêutico | Sinalizar automaticamente itens com `quantidadeAtual <= estoqueMinimo` e itens com vencimento em até 60 dias (ou já vencidos), oferecendo reposição rápida no painel. |
| **RF09** | **Emissão de Receitas Médicas** | Alta | Médico | Permitir ao médico prescrever receita (`POST /api/receitas`) associando médico, paciente, medicamento, quantidade prescrita, posologia e dias de validade, gerando código único `REC-2026-XXX` com status `PENDENTE`. |
| **RF10** | **Dispensação Integrada de Receitas** | Alta | Farmacêutico | Ao dispensar uma receita (`POST /api/receitas/{id}/dispensar`), baixar automaticamente a quantidade prescrita no estoque, gerar movimentação `SAIDA` auditável e alterar o status para `DISPENSADA`. |
| **RF11** | **Gestão de Alarmes de Doses** | Média | Paciente | Permitir criar (`POST /api/alarmes`), listar (`GET /api/alarmes`) e excluir (`DELETE /api/alarmes/{id}`) lembretes de horário e instrução de dosagem por medicamento. |
| **RF12** | **Confirmação de Dose Tomada no Dia** | Média | Paciente | Permitir alternar o estado `tomadoHoje` do alarme (`POST /api/alarmes/{id}/toggle`), gravando data e hora da última confirmação. |

---

## 2. Requisitos Não Funcionais (RNF)

| Código | Categoria | Requisito Não Funcional | Critério de Verificação |
| :--- | :--- | :--- | :--- |
| **RNF01** | **Tecnologia e Portabilidade** | O backend deve ser desenvolvido em **Java 17+** usando bibliotecas padrão do JDK (`com.sun.net.httpserver.HttpServer`) e gerenciamento Maven (`pom.xml`), executável no IntelliJ IDEA e via CLI. | Compilação e execução sem dependências proprietárias externas em Windows/Linux. |
| **RNF02** | **Arquitetura em Camadas** | O código deve seguir separação clara entre `model`, `repository`, `service` e `server`, aplicando boas práticas de **Clean Code**. | Revisão estática e conformidade com diagrama de classes UML. |
| **RNF03** | **Persistência e Esquema Relacional** | O sistema deve persistir dados em arquivo JSON (`data/medstock-db.json`) de forma *thread-safe* e manter esquema relacional equivalente (`database/schema.sql`) com integridade referencial e `CHECK` constraints. | Testes de persistência em disco (`MedStockRepositoryTest`) e validação DDL SQL. |
| **RNF04** | **Disponibilidade Offline / Modo Demo** | A interface Web (`src/main/resources/web/`) deve detectar ausência de servidor backend e operar automaticamente em **Modo Demo Offline** via `localStorage`, além de possuir versão standalone (`medstock-unifan-standalone.html`). | Abertura direta do `index.html` no navegador mantendo todas as funcionalidades CRUD. |
| **RNF05** | **Qualidade e Cobertura de Testes** | A suíte automatizada com **JUnit 5** deve incluir testes unitários e de integração com cobertura **> 80%** das classes e métodos principais, com relatório gerado pelo **JaCoCo**. | Execução de `mvn test` / `mvn verify` e relatório `target/site/jacoco/index.html`. |
| **RNF06** | **Documentação Técnica e de Código** | Todas as classes e métodos públicos principais devem possuir comentários **JavaDoc** (compatíveis com **Doxygen**), acompanhados de `DOCUMENTACAO.md`, Manual do Desenvolvedor e Manual do Usuário. | Geração de JavaDoc sem erros críticos (`mvn javadoc:javadoc`). |
| **RNF07** | **Rastreabilidade e Integridade** | Toda alteração de estoque deve gerar registro histórico contendo identificador do operador responsável e carimbo temporal ISO-8601. | Auditoria na aba Movimentações e testes de serviço. |
| **RNF08** | **Usabilidade e Responsividade** | A interface deve ser responsiva para desktop e dispositivos móveis, com feedback visual imediato (*toasts* de confirmação/erro e badges de status). | Inspeção visual em diferentes resoluções e fluxo de apresentação ao vivo. |

---

## 3. Matriz de Rastreabilidade (RF × Casos de Uso × Classes × Testes)

| Requisito | Caso de Uso | Classes Java Principais | Endpoint REST | Cobertura em Testes |
| :--- | :--- | :--- | :--- | :--- |
| **RF01, RF02** | `UC01` | `Usuario`, `PerfilUsuario`, `AuthService`, `ApiController` | `POST /api/auth/login` | `AuthServiceTest`, `ApiControllerIntegrationTest` |
| **RF03** | `UC02` | `EstoqueService`, `ReceitaService`, `AlarmeService`, `ApiController` | `GET /api/dashboard` | `ApiControllerIntegrationTest` |
| **RF04, RF05** | `UC03` | `Medicamento`, `EstoqueService`, `MedStockRepository`, `ApiController` | `GET/POST/DELETE /api/medicamentos` | `MedicamentoTest`, `EstoqueServiceTest`, `ApiControllerIntegrationTest` |
| **RF06, RF07, RF08** | `UC04`, `UC05`, `UC08` | `MovimentacaoEstoque`, `TipoMovimentacao`, `Medicamento`, `EstoqueService` | `GET/POST /api/movimentacoes` | `MedicamentoTest`, `EstoqueServiceTest`, `ApiControllerIntegrationTest` |
| **RF09, RF10** | `UC06`, `UC07`, `UC09` | `Receita`, `ReceitaService`, `EstoqueService`, `ApiController` | `GET/POST /api/receitas`, `POST .../dispensar` | `ReceitaServiceTest`, `EstoqueServiceTest`, `ApiControllerIntegrationTest` |
| **RF11, RF12** | `UC10`, `UC11` | `AlarmeDose`, `AlarmeService`, `ApiController` | `GET/POST/DELETE /api/alarmes`, `POST .../toggle` | `AlarmeServiceTest`, `ApiControllerIntegrationTest` |

