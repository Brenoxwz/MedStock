# Diagramas de Arquitetura e UML — MedStock UNIFAN

**Instituição:** Centro Universitário Alfredo Nasser (UNIFAN)  
**Curso:** Engenharia de Software | **Disciplina:** Engenharia de Software II  
**Professor:** Cláudio | **Turma:** ESN3/2026-2  
**Acadêmico:** Breno dos Santos Cambraia

---

## Arquivos Editáveis (Draw.io) e Imagens Exportadas

| Diagrama | Fonte Draw.io | Imagem SVG | Imagem PNG |
| :--- | :--- | :--- | :--- |
| **Diagrama de Caso de Uso (UML)** | [caso-de-uso.drawio](diagramas/caso-de-uso.drawio) | [caso-de-uso.svg](diagramas/caso-de-uso.svg) | [caso-de-uso.png](diagramas/caso-de-uso.png) |
| **Diagrama de Classes (UML)** | [diagrama-de-classes.drawio](diagramas/diagrama-de-classes.drawio) | [diagrama-de-classes.svg](diagramas/diagrama-de-classes.svg) | [diagrama-de-classes.png](diagramas/diagrama-de-classes.png) |
| **Wireframes das Telas** | [wireframes-telas.drawio](diagramas/wireframes-telas.drawio) | [wireframes-telas.svg](diagramas/wireframes-telas.svg) | [wireframes-telas.png](diagramas/wireframes-telas.png) |

---

## 1. Diagrama de Caso de Uso (UML)

![Diagrama de Caso de Uso - MedStock UNIFAN](diagramas/caso-de-uso.svg)

```mermaid
flowchart LR
    U(["Usuário (Autenticado)"])
    F(["Farmacêutico / Estoque"])
    M(["Médico Prescritor"])
    P(["Paciente"])

    F -->|herda| U
    M -->|herda| U
    P -->|herda| U

    subgraph Sistema["Sistema MedStock UNIFAN"]
        UC01(("UC01: Autenticar no Sistema"))
        UC02(("UC02: Visualizar Dashboard e Alertas"))
        UC03(("UC03: Gerenciar Medicamentos"))
        UC04(("UC04: Movimentar Estoque"))
        UC05(("UC05: Validar Saldo Disponível"))
        UC06(("UC06: Consultar Auditoria"))
        UC07(("UC07: Dispensar Receita Médica"))
        UC08(("UC08: Emitir Receita Médica"))
        UC09(("UC09: Consultar Receitas"))
        UC10(("UC10: Gerenciar Alarmes de Doses"))
        UC11(("UC11: Confirmar Dose Tomada"))
    end

    U --- UC01
    F --- UC02
    F --- UC03
    F --- UC04
    F --- UC06
    F --- UC07
    M --- UC08
    M --- UC09
    P --- UC09
    P --- UC10
    P --- UC11

    UC04 -. "«include»" .-> UC05
    UC07 -. "«include»" .-> UC04
    UC11 -. "«extend»" .-> UC10
```

---

## 2. Diagrama de Classes (UML Completo)

![Diagrama de Classes - MedStock UNIFAN](diagramas/diagrama-de-classes.svg)

```mermaid
classDiagram
    class Main {
        -int PORT$
        +main(String[] args)$ void
    }

    class ApiController {
        -MedStockRepository repository
        -AuthService authService
        -EstoqueService estoqueService
        -ReceitaService receitaService
        -AlarmeService alarmeService
        -Path webRoot
        +registerRoutes(HttpServer server) void
        -handleApi(HttpExchange exchange) void
        -handleStatic(HttpExchange exchange) void
    }

    class JsonUtil {
        +stringify(Object value)$ String
        +parse(String json)$ Object
        +parseObject(String json)$ Map~String, Object~
    }

    class MedStockRepository {
        -Path storagePath
        -List~Usuario~ usuarios
        -List~Medicamento~ medicamentos
        -List~MovimentacaoEstoque~ movimentacoes
        -List~Receita~ receitas
        -List~AlarmeDose~ alarmes
        +save() void
        +findUsuarioById(String id) Optional~Usuario~
        +findUsuarioByEmail(String email) Optional~Usuario~
        +findMedicamentoById(String id) Optional~Medicamento~
        +findReceitaById(String id) Optional~Receita~
        +findAlarmeById(String id) Optional~AlarmeDose~
    }

    class AuthService {
        -MedStockRepository repository
        +autenticar(String email, String senha) Optional~Usuario~
    }

    class EstoqueService {
        -MedStockRepository repository
        +listarMedicamentos() List~Medicamento~
        +listarAlertasEstoqueBaixo() List~Medicamento~
        +listarProximosVencimentos(int dias) List~Medicamento~
        +cadastrarMedicamento(Medicamento novo, Usuario op) Medicamento
        +movimentarEstoque(String medId, TipoMovimentacao tipo, int qtd, String obs, Usuario op) MovimentacaoEstoque
        +removerMedicamento(String medId) void
    }

    class ReceitaService {
        -MedStockRepository repository
        -EstoqueService estoqueService
        +listarReceitas() List~Receita~
        +emitirReceita(String medId, String pacId, String medicamId, int qtd, String posologia, int dias) Receita
        +dispensarReceita(String receitaId, Usuario farmaceutico) Receita
    }

    class AlarmeService {
        -MedStockRepository repository
        +listarAlarmes() List~AlarmeDose~
        +criarAlarme(String pacId, String medId, String horario, String instrucao) AlarmeDose
        +alternarDoseTomada(String alarmeId) AlarmeDose
        +removerAlarme(String alarmeId) void
    }

    class Usuario {
        -String id
        -String nome
        -String email
        -String senha
        -PerfilUsuario perfil
        -String registro
    }

    class PerfilUsuario {
        <<enumeration>>
        ADMIN_FARMACIA
        MEDICO
        PACIENTE
        +getDescricao() String
    }

    class TipoMovimentacao {
        <<enumeration>>
        ENTRADA
        SAIDA
        AJUSTE
        DESCARTE_VENCIDO
    }

    class Medicamento {
        -String id
        -String codigoBarras
        -String nome
        -String principioAtivo
        -String categoria
        -String dosagem
        -String fabricante
        -String lote
        -String dataValidade
        -int quantidadeAtual
        -int estoqueMinimo
        -String unidadeMedida
        -String localizacao
        -boolean controlado
        +isEstoqueBaixo() boolean
        +isProximoVencimento(int diasLimite) boolean
        +isVencido() boolean
    }

    class MovimentacaoEstoque {
        -String id
        -String medicamentoId
        -String usuarioId
        -TipoMovimentacao tipo
        -int quantidade
        -int saldoAnterior
        -int saldoPosterior
        -String observacao
        -String dataMovimentacao
    }

    class Receita {
        -String id
        -String codigoReceita
        -String medicoId
        -String pacienteId
        -String medicamentoId
        -int quantidadePrescrita
        -String posologia
        -String dataEmissao
        -String dataValidade
        -String status
    }

    class AlarmeDose {
        -String id
        -String pacienteId
        -String medicamentoId
        -String horario
        -String dosagemInstrucao
        -boolean ativo
        -boolean tomadoHoje
        -String ultimaConfirmacao
    }

    Main ..> ApiController
    ApiController ..> JsonUtil
    ApiController --> AuthService
    ApiController --> EstoqueService
    ApiController --> ReceitaService
    ApiController --> AlarmeService
    ReceitaService --> EstoqueService
    AuthService --> MedStockRepository
    EstoqueService --> MedStockRepository
    ReceitaService --> MedStockRepository
    AlarmeService --> MedStockRepository
    Usuario --> PerfilUsuario
    MovimentacaoEstoque --> TipoMovimentacao
    Medicamento "1" --> "*" MovimentacaoEstoque : gera
    Usuario "1" --> "*" MovimentacaoEstoque : executa
    Usuario "1" --> "*" Receita : prescreve/recebe
    Medicamento "1" --> "*" Receita : compõe
    Usuario "1" --> "*" AlarmeDose : configura
    Medicamento "1" --> "*" AlarmeDose : agenda
```

---

## 3. Diagrama Entidade-Relacionamento (DER)

```mermaid
erDiagram
    USUARIOS ||--o{ MOVIMENTACOES_ESTOQUE : registra
    MEDICAMENTOS ||--o{ MOVIMENTACOES_ESTOQUE : possui
    USUARIOS ||--o{ RECEITAS : "emite / recebe"
    MEDICAMENTOS ||--o{ RECEITAS : prescrito_em
    USUARIOS ||--o{ ALARMES_DOSES : agenda
    MEDICAMENTOS ||--o{ ALARMES_DOSES : lembrado_em

    USUARIOS {
        varchar id PK
        varchar nome
        varchar email UK
        varchar perfil
        varchar registro_crm
    }
    MEDICAMENTOS {
        varchar id PK
        varchar codigo_barras UK
        varchar nome
        varchar lote
        date data_validade
        int quantidade_atual
        int estoque_minimo
    }
    MOVIMENTACOES_ESTOQUE {
        varchar id PK
        varchar medicamento_id FK
        varchar usuario_id FK
        varchar tipo
        int quantidade
        int saldo_anterior
        int saldo_posterior
    }
    RECEITAS {
        varchar id PK
        varchar codigo_receita UK
        varchar medico_id FK
        varchar paciente_id FK
        varchar medicamento_id FK
        int quantidade_prescrita
        varchar status
    }
    ALARMES_DOSES {
        varchar id PK
        varchar paciente_id FK
        varchar medicamento_id FK
        varchar horario
        boolean tomado_hoje
    }
```

---

## 4. Fluxo de Dispensação de Receita (Sequência)

```mermaid
sequenceDiagram
    actor Farmaceutico
    participant WebUI as Interface Web
    participant API as ApiController
    participant RecSvc as ReceitaService
    participant EstSvc as EstoqueService
    participant Repo as MedStockRepository

    Farmaceutico->>WebUI: Clica em "Dispensar & Baixar Estoque"
    WebUI->>API: POST /api/receitas/{id}/dispensar
    API->>RecSvc: dispensarReceita(id, farmaceutico)
    RecSvc->>EstSvc: movimentarEstoque(medId, SAIDA, qtd)
    EstSvc->>Repo: Valida saldo >= qtd e atualiza quantidadeAtual
    EstSvc->>Repo: Grava MovimentacaoEstoque (SAIDA)
    RecSvc->>Repo: Atualiza status da Receita para DISPENSADA e salva JSON
    API-->>WebUI: HTTP 200 OK (Receita atualizada)
    WebUI-->>Farmaceutico: Atualiza saldo e exibe toast de confirmação
```
