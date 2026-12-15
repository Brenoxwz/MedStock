# Protótipo de Interface (Wireframes & Mockups) — MedStock UNIFAN

**Etapa 3 do Planejamento de Sprints:** *"Desenhar o esboço das telas principais do sistema (como a tela de login, o painel de controle do paciente/médico e a listagem de medicamentos) para guiar o desenvolvimento do front-end."*

---

## 1. Mapa Visual dos Wireframes

- Arquivo editável Draw.io: [wireframes-telas.drawio](diagramas/wireframes-telas.drawio)
- Imagem SVG: [wireframes-telas.svg](diagramas/wireframes-telas.svg)
- Imagem PNG: [wireframes-telas.png](diagramas/wireframes-telas.png)

![Wireframes das Telas Principais](diagramas/wireframes-telas.svg)

---

## 2. Especificação das Telas Implementadas (`src/main/resources/web/`)

1. **Tela de Login (`#login-view`):**
   - Coluna institucional com resumo do sistema (`Controle de Lotes`, `Baixa por Receita`, `Alarmes de Doses`, `Auditoria Completa`).
   - Formulário por e-mail/senha + botões de acesso rápido para os 3 perfis (`Farmacêutico / Estoque`, `Médico Prescritor`, `Paciente`).
2. **Painel Geral / Dashboard (`#tab-dashboard`):**
   - Barra lateral fixa (`sidebar`) com navegação por abas e botão `Trocar Perfil / Sair`.
   - 6 cards de KPIs, gráfico comparativo de barras (saldo atual vs. estoque mínimo), painel de alertas prioritários com reposição rápida (`+ Repor 30`) e últimas movimentações.
3. **Medicamentos & Estoque (`#tab-medicamentos`):**
   - Campo de busca instantânea (nome, princípio ativo, EAN, lote), filtro por categoria, toggle "Somente Alertas", modal de novo cadastro e ações rápidas (`+10`, `-5`, `Excluir`).
4. **Movimentações & Auditoria (`#tab-movimentacoes`):**
   - Formulário para registrar `ENTRADA`, `SAIDA`, `AJUSTE` e `DESCARTE_VENCIDO`, seguido pela tabela auditável com `Saldo Anterior → Saldo Posterior`, observação, usuário e data/hora.
5. **Receitas Médicas (`#tab-receitas`):**
   - Painel de emissão médica (visível/habilitado para `MEDICO`) e listagem de receitas com botão **Dispensar & Baixar Estoque** (para `ADMIN_FARMACIA`).
6. **Alarmes de Doses (`#tab-alarmes`):**
   - Formulário de criação de lembretes (medicamento, horário `HH:MM`, instrução) e cards ordenados cronologicamente com confirmação `Tomar / Tomada Hoje`.

