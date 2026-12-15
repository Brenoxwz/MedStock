# Revisão de Código, Clean Code e Refatoração — MedStock UNIFAN

**Critério da Rubrica:** *"Revisão de código e refatoração (Peso 20%): Revisão cruzada realizada com rigor. Pull requests com revisão detalhada. Código refatorado seguindo boas práticas (Clean Code)."*  
**Responsável:** Breno dos Santos Cambraia | **Disciplina:** Engenharia de Software II (UNIFAN)

---

## 1. Registro de Revisões e Refatorações Realizadas

| PR / Revisão | Arquivo(s) Analisado(s) | Apontamento Identificado | Refatoração Aplicada (Clean Code) |
| :--- | :--- | :--- | :--- |
| **PR #01 — Decomposição do Controlador REST** | `ApiController.java` | O método `handleApi()` concentrava 180+ linhas com todas as rotas misturadas em um único bloco condicional. | Decomposto em handlers coesos por domínio (`routeApiRequest`, `handleLogin`, `handleDashboard`, `handleUsuarios`, `handleMedicamentos`, `handleMovimentacoes`, `handleReceitas`, `handleAlarmes`) e extração de `loadStaticContent()`. |
| **PR #02 — Tratamento Defensivo de Datas no Domínio** | `Medicamento.java` | `isProximoVencimento()` e `isVencido()` duplicavam verificação de string vazia e `LocalDate.parse()` sem proteger contra datas malformadas. | Criado helper privado `parseDataValidade()` retornando `Optional<LocalDate>` com captura segura de `DateTimeParseException`. |
| **PR #03 — Legibilidade no Repositório JSON** | `MedStockRepository.java` | `loadFromDisk()` realizava o mapeamento de todas as 5 entidades inline, gerando método extenso e casts repetidos. | Extraídos mappers dedicados (`mapToUsuario`, `mapToMedicamento`, `mapToMovimentacao`, `mapToReceita`, `mapToAlarme`) e helper tipado `getMapList()`. |
| **PR #04 — Coesão nos Serviços de Negócio** | `EstoqueService.java`, `AuthService.java`, `ReceitaService.java`, `AlarmeService.java` | `movimentarEstoque()` misturava cálculo de saldo com fluxo de auditoria; validação de horário/nulos podia ser reforçada. | Extraído `calcularNovoSaldo()`, adicionadas validações `Objects.requireNonNull` e proteção contra tipo/horário inválidos sem alterar contratos da API. |
| **PR #05 — Padronização de JavaDoc / Doxygen** | Todo `src/main/java/br/edu/unifan/medstock/**` | Faltavam tags `@param`, `@return` e `@throws` em modelos, getters/setters e serviços principais. | Adicionado JavaDoc completo em 100% das classes, enums, construtores e métodos públicos + `maven-javadoc-plugin` e `Doxyfile`. |

---

## 2. Checklist de Boas Práticas Aplicadas

1. **Funções Pequenas e de Responsabilidade Única:** nenhum método de serviço ou controlador excede a responsabilidade de sua camada.
2. **Eliminação de Duplicação (DRY):** parsing de datas, serialização de mapas/coleções (`writeMap`, `writeCollection` em `JsonUtil`) e leitura de listas JSON centralizados.
3. **Fail-Fast e Retornos Antecipados:** entradas inválidas lançam `IllegalArgumentException` ou `IllegalStateException` antes de alterar estado em memória ou disco.
4. **Template Formal de Pull Request:** padronizado em `.github/pull_request_template.md` para todas as entregas futuras da equipe.

