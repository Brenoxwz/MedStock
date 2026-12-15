# 💊 MedStock UNIFAN — Sistema de Controle de Estoque de Medicamentos, Receitas & Doses

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.9%2B-C71A36?style=for-the-badge&logo=apachemaven)
![JUnit5](https://img.shields.io/badge/Tests-JUnit%205-25A162?style=for-the-badge&logo=junit5)
![JaCoCo](https://img.shields.io/badge/Coverage-%3E80%25%20JaCoCo-0ea5e9?style=for-the-badge)
![UNIFAN](https://img.shields.io/badge/UNIFAN-Engenharia%20de%20Software%20II-0f766e?style=for-the-badge)

Projeto acadêmico desenvolvido para a disciplina **Engenharia de Software II** (**Centro Universitário Alfredo Nasser — UNIFAN**, Prof. Cláudio, Turma **ESN3/2026-2**, Acadêmico **Breno dos Santos Cambraia**).

O **MedStock UNIFAN** resolve o ciclo completo de uma farmácia clínica/ambulatorial:
- **Controle de Estoque e Lotes** com alertas automáticos de estoque mínimo e proximidade de vencimento (60 dias).
- **Auditoria de Movimentações** (`ENTRADA`, `SAIDA`, `AJUSTE`, `DESCARTE_VENCIDO`) com saldo anterior/posterior e operador responsável.
- **Prescrição & Dispensação de Receitas Médicas** com baixa automática no estoque no momento da entrega ao paciente.
- **Alarmes de Horários de Doses** para o paciente acompanhar e confirmar seus horários diários.
- **Múltiplos Perfis de Acesso** (`Farmacêutico / Estoque`, `Médico`, `Paciente`).

---

## Como Visualizar e Executar o Sistema

### Opção 1 — Executando o Backend Java 17 (IntelliJ IDEA ou Terminal)
1. Abra a pasta do projeto no **IntelliJ IDEA** (ele reconhecerá o `pom.xml` automaticamente).
2. Execute a classe `br.edu.unifan.medstock.Main`.
3. Acesse **http://localhost:8080** (o navegador será aberto automaticamente).

Ou via terminal com JDK 17+ e Maven:
```bash
# Testes unitários e de integração + relatório JaCoCo (target/site/jacoco/index.html)
mvn test

# Validação de cobertura >80% e build completo
mvn verify

# Gerar JavaDoc (target/site/apidocs/index.html)
mvn javadoc:javadoc

# Executar aplicação
mvn compile exec:java -Dexec.mainClass="br.edu.unifan.medstock.Main"
```

No Windows com JDK no PATH:
```bat
scripts\run-java.bat
```

### Opção 2 — Visualização Instantânea via Node.js
```bash
node preview/server.js
```
Ou dê um duplo clique em `scripts/run-preview.bat` e acesse **http://localhost:8080**.

### Opção 3 — Abertura Direta (Modo Demo Offline)
Abra `src/main/resources/web/index.html` ou `medstock-unifan-standalone.html` diretamente no navegador (persistência automática em `localStorage`).

---

## Perfis de Acesso para Demonstração

| Perfil | E-mail | Senha | Foco da Tela |
| :--- | :--- | :--- | :--- |
| **Farmacêutico / Estoque** | `farmacia@unifan.edu.br` | `123456` | Painel Geral, Estoque, Lotes e Dispensação |
| **Médico** | `medico@unifan.edu.br` | `123456` | Emissão de Receitas e Consulta de Estoque |
| **Paciente** | `paciente@unifan.edu.br` | `123456` | Alarmes de Doses e Minhas Receitas |

---

## Documentação e Entregáveis da Disciplina

- **Documentação Principal (Manuais do Dev, Usuário e Arquitetura):** [`DOCUMENTACAO.md`](DOCUMENTACAO.md)
- **Requisitos Funcionais & Não Funcionais:** [`docs/00-requisitos-sistema.md`](docs/00-requisitos-sistema.md)
- **Planejamento de Sprints, Distribuição e Tickets (Taiga):** [`docs/01-planejamento-sprints-taiga.md`](docs/01-planejamento-sprints-taiga.md)
- **Diagramas UML, DER e Sequência (Mermaid + Draw.io + SVG/PNG):** [`docs/02-diagramas-arquitetura.md`](docs/02-diagramas-arquitetura.md) e [`docs/diagramas/`](docs/diagramas/)
- **Protótipo de Interface (Wireframes):** [`docs/06-prototipo-wireframes.md`](docs/06-prototipo-wireframes.md)
- **Revisão de Código & Clean Code:** [`docs/05-revisao-codigo-clean-code.md`](docs/05-revisao-codigo-clean-code.md)
- **Guia IntelliJ + JDK + GitHub:** [`docs/03-guia-github-intellij.md`](docs/03-guia-github-intellij.md)
- **Entrega Classroom (PDF):** [`docs/ENTREGA-CLASSROOM-UML-REQUISITOS.pdf`](docs/ENTREGA-CLASSROOM-UML-REQUISITOS.pdf)
- **Slides de Apresentação:** [`SLIDES-APRESENTACAO.html`](SLIDES-APRESENTACAO.html)
- **Dossiê de Apresentação ao Professor:** [`APRESENTACAO-PROFESSOR.html`](APRESENTACAO-PROFESSOR.html)
