/**
 * MedStock UNIFAN - Front-end Application Controller
 * Conecta automaticamente na API REST (Java/Node) ou entra em Modo Demo Offline (localStorage)
 * caso o arquivo index.html seja aberto diretamente sem servidor.
 */

const DEMO_SEED = {
  usuarios: [
    { id: 'usr-1', nome: 'Ana Paula Souza', email: 'farmacia@unifan.edu.br', senha: '123456', perfil: 'ADMIN_FARMACIA', perfilDescricao: 'Farmacêutico / Estoque', registro: 'CRF-GO 8412' },
    { id: 'usr-2', nome: 'Dr. Carlos Eduardo Mendes', email: 'medico@unifan.edu.br', senha: '123456', perfil: 'MEDICO', perfilDescricao: 'Médico', registro: 'CRM-GO 19450' },
    { id: 'usr-3', nome: 'Lucas Ferreira Lima', email: 'paciente@unifan.edu.br', senha: '123456', perfil: 'PACIENTE', perfilDescricao: 'Paciente', registro: 'Prontuário #2026-089' }
  ],
  medicamentos: [
    { id: 'med-1', codigoBarras: '7891000100011', nome: 'Amoxicilina 500mg', principioAtivo: 'Amoxicilina Tri-hidratada', categoria: 'Antibiótico', dosagem: '500 mg', fabricante: 'Medley', lote: 'LOT-2026-A1', dataValidade: '2027-06-15', quantidadeAtual: 140, estoqueMinimo: 40, unidadeMedida: 'Cápsulas', localizacao: 'Prateleira A-01', controlado: true },
    { id: 'med-2', codigoBarras: '7891000100028', nome: 'Dipirona Sódica 500mg', principioAtivo: 'Dipirona Monoidratada', categoria: 'Analgésico', dosagem: '500 mg', fabricante: 'EMS', lote: 'LOT-2026-B4', dataValidade: '2027-11-30', quantidadeAtual: 280, estoqueMinimo: 60, unidadeMedida: 'Comprimidos', localizacao: 'Prateleira B-02', controlado: false },
    { id: 'med-3', codigoBarras: '7891000100035', nome: 'Losartana Potássica 50mg', principioAtivo: 'Losartana Potássica', categoria: 'Anti-hipertensivo', dosagem: '50 mg', fabricante: 'Neo Química', lote: 'LOT-2026-C9', dataValidade: '2027-02-20', quantidadeAtual: 24, estoqueMinimo: 50, unidadeMedida: 'Comprimidos', localizacao: 'Prateleira C-04', controlado: false },
    { id: 'med-4', codigoBarras: '7891000100042', nome: 'Insulina NPH 100UI/mL', principioAtivo: 'Insulina Humana NPH', categoria: 'Endócrino', dosagem: '100 UI/mL', fabricante: 'Novo Nordisk', lote: 'LOT-2026-R2', dataValidade: '2026-12-28', quantidadeAtual: 12, estoqueMinimo: 20, unidadeMedida: 'Frascos', localizacao: 'Geladeira G-01', controlado: false },
    { id: 'med-5', codigoBarras: '7891000100059', nome: 'Omeprazol 20mg', principioAtivo: 'Omeprazol', categoria: 'Gástrico', dosagem: '20 mg', fabricante: 'Eurofarma', lote: 'LOT-2026-D7', dataValidade: '2028-03-18', quantidadeAtual: 195, estoqueMinimo: 45, unidadeMedida: 'Cápsulas', localizacao: 'Prateleira B-05', controlado: false },
    { id: 'med-6', codigoBarras: '7891000100066', nome: 'Clonazepam 2mg', principioAtivo: 'Clonazepam', categoria: 'Psicotrópico', dosagem: '2 mg', fabricante: 'Roche', lote: 'LOT-2026-P3', dataValidade: '2027-08-10', quantidadeAtual: 18, estoqueMinimo: 25, unidadeMedida: 'Comprimidos', localizacao: 'Cofre Controlados', controlado: true }
  ],
  movimentacoes: [
    { id: 'mov-1', medicamentoId: 'med-1', medicamentoNome: 'Amoxicilina 500mg', usuarioId: 'usr-1', usuarioNome: 'Ana Paula Souza', tipo: 'ENTRADA', quantidade: 150, saldoAnterior: 0, saldoPosterior: 150, observacao: 'Recebimento Nota Fiscal #4419 - Distribuidora Goiás', dataMovimentacao: '2026-11-28T09:15:00' },
    { id: 'mov-2', medicamentoId: 'med-1', medicamentoNome: 'Amoxicilina 500mg', usuarioId: 'usr-1', usuarioNome: 'Ana Paula Souza', tipo: 'SAIDA', quantidade: 10, saldoAnterior: 150, saldoPosterior: 140, observacao: 'Dispensação ambulatorial - Receita REC-2026-001', dataMovimentacao: '2026-11-30T14:30:00' },
    { id: 'mov-3', medicamentoId: 'med-3', medicamentoNome: 'Losartana Potássica 50mg', usuarioId: 'usr-1', usuarioNome: 'Ana Paula Souza', tipo: 'SAIDA', quantidade: 36, saldoAnterior: 60, saldoPosterior: 24, observacao: 'Saída para ala de cardiologia (estoque abaixo do mínimo)', dataMovimentacao: '2026-12-01T11:20:00' }
  ],
  receitas: [
    { id: 'rec-1', codigoReceita: 'REC-2026-001', medicoId: 'usr-2', medicoNome: 'Dr. Carlos Eduardo Mendes', pacienteId: 'usr-3', pacienteNome: 'Lucas Ferreira Lima', medicamentoId: 'med-1', medicamentoNome: 'Amoxicilina 500mg', quantidadePrescrita: 21, posologia: '1 cápsula de 8 em 8 horas por 7 dias', dataEmissao: '2026-12-01', dataValidade: '2026-12-11', status: 'PENDENTE' },
    { id: 'rec-2', codigoReceita: 'REC-2026-002', medicoId: 'usr-2', medicoNome: 'Dr. Carlos Eduardo Mendes', pacienteId: 'usr-3', pacienteNome: 'Lucas Ferreira Lima', medicamentoId: 'med-5', medicamentoNome: 'Omeprazol 20mg', quantidadePrescrita: 30, posologia: '1 cápsula em jejum pela manhã por 30 dias', dataEmissao: '2026-11-29', dataValidade: '2026-12-29', status: 'DISPENSADA' }
  ],
  alarmes: [
    { id: 'alm-1', pacienteId: 'usr-3', medicamentoId: 'med-5', medicamentoNome: 'Omeprazol 20mg', horario: '07:00', dosagemInstrucao: '1 cápsula em jejum (antes do café)', ativo: true, tomadoHoje: true, ultimaConfirmacao: '2026-12-02 07:04' },
    { id: 'alm-2', pacienteId: 'usr-3', medicamentoId: 'med-1', medicamentoNome: 'Amoxicilina 500mg', horario: '14:00', dosagemInstrucao: '1 cápsula com água (ciclo 8/8h)', ativo: true, tomadoHoje: false, ultimaConfirmacao: '' },
    { id: 'alm-3', pacienteId: 'usr-3', medicamentoId: 'med-3', medicamentoNome: 'Losartana Potássica 50mg', horario: '20:00', dosagemInstrucao: '1 comprimido após o jantar', ativo: true, tomadoHoje: false, ultimaConfirmacao: '' }
  ]
};

const state = {
  user: null,
  offlineMode: false,
  usuarios: [],
  medicamentos: [],
  movimentacoes: [],
  receitas: [],
  alarmes: []
};

const TAB_TITLES = {
  dashboard: ['Painel Geral', 'Visão consolidada do estoque hospitalar e alertas ativos'],
  medicamentos: ['Medicamentos & Estoque', 'Cadastro, busca por lote/EAN e entradas ou saídas rápidas'],
  movimentacoes: ['Movimentações & Auditoria', 'Histórico rastreável de saldos e operações por usuário'],
  receitas: ['Receitas Médicas', 'Prescrição clínica e dispensação com baixa automática no estoque'],
  alarmes: ['Alarmes de Doses', 'Cronograma diário e confirmação de horários pelo paciente']
};

function getLocalDb() {
  const key = 'medstock_unifan_db_v1';
  const raw = localStorage.getItem(key);
  if (!raw) {
    localStorage.setItem(key, JSON.stringify(DEMO_SEED));
    return structuredClone(DEMO_SEED);
  }
  return JSON.parse(raw);
}

function saveLocalDb(db) {
  localStorage.setItem('medstock_unifan_db_v1', JSON.stringify(db));
}

function enrichMed(m) {
  const today = new Date();
  const exp = new Date(m.dataValidade + 'T00:00:00');
  const diffDays = Math.ceil((exp - today) / (1000 * 60 * 60 * 24));
  return {
    ...m,
    estoqueBaixo: m.quantidadeAtual <= m.estoqueMinimo,
    proximoVencimento: diffDays <= 60,
    vencido: diffDays < 0
  };
}

async function apiRequest(path, method = 'GET', body = null) {
  if (window.location.protocol === 'file:' || state.offlineMode) {
    return offlineRouter(path, method, body);
  }

  try {
    const res = await fetch(path, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: body ? JSON.stringify(body) : undefined
    });
    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.erro || 'Erro ao processar solicitação.');
    }
    state.offlineMode = false;
    return data;
  } catch (err) {
    if (err.name === 'TypeError') {
      state.offlineMode = true;
      updateConnectionPill();
      return offlineRouter(path, method, body);
    }
    throw err;
  }
}

function offlineRouter(path, method, body) {
  state.offlineMode = true;
  const db = getLocalDb();

  if (method === 'POST' && path === '/api/auth/login') {
    const found = db.usuarios.find(
      u => u.email.toLowerCase() === String(body.email || '').trim().toLowerCase() && u.senha === body.senha
    );
    if (!found) throw new Error('E-mail ou senha inválidos.');
    return { usuario: found };
  }
  if (method === 'GET' && path === '/api/usuarios') return { usuarios: db.usuarios };
  if (method === 'GET' && path === '/api/medicamentos') return { medicamentos: db.medicamentos.map(enrichMed) };
  if (method === 'GET' && path === '/api/movimentacoes') return { movimentacoes: db.movimentacoes };
  if (method === 'GET' && path === '/api/receitas') return { receitas: db.receitas };
  if (method === 'GET' && path === '/api/alarmes') return { alarmes: db.alarmes };

  if (method === 'POST' && path === '/api/medicamentos') {
    const novo = {
      ...body,
      id: 'med-' + Math.random().toString(36).slice(2, 8),
      quantidadeAtual: Number(body.quantidadeAtual),
      estoqueMinimo: Number(body.estoqueMinimo)
    };
    db.medicamentos.push(novo);
    if (novo.quantidadeAtual > 0) {
      db.movimentacoes.unshift({
        id: 'mov-' + Math.random().toString(36).slice(2, 8),
        medicamentoId: novo.id,
        medicamentoNome: novo.nome,
        usuarioId: state.user?.id || 'usr-1',
        usuarioNome: state.user?.nome || 'Sistema',
        tipo: 'ENTRADA',
        quantidade: novo.quantidadeAtual,
        saldoAnterior: 0,
        saldoPosterior: novo.quantidadeAtual,
        observacao: 'Saldo inicial no cadastro do medicamento',
        dataMovimentacao: new Date().toISOString().slice(0, 19)
      });
    }
    saveLocalDb(db);
    return { medicamento: enrichMed(novo) };
  }

  if (method === 'DELETE' && path.startsWith('/api/medicamentos/')) {
    const id = path.split('/').pop();
    db.medicamentos = db.medicamentos.filter(m => m.id !== id);
    saveLocalDb(db);
    return { removido: true };
  }

  if (method === 'POST' && path === '/api/movimentacoes') {
    const med = db.medicamentos.find(m => m.id === body.medicamentoId);
    if (!med) throw new Error('Medicamento não encontrado.');
    const qtd = Number(body.quantidade);
    if (qtd <= 0) throw new Error('Quantidade deve ser maior que zero.');
    const prev = med.quantidadeAtual;
    let next = prev;
    if (body.tipo === 'ENTRADA') next = prev + qtd;
    else if (body.tipo === 'SAIDA' || body.tipo === 'DESCARTE_VENCIDO') {
      if (prev < qtd) throw new Error(`Estoque insuficiente para ${med.nome}. Disponível: ${prev}`);
      next = prev - qtd;
    } else if (body.tipo === 'AJUSTE') next = qtd;
    med.quantidadeAtual = next;
    const mov = {
      id: 'mov-' + Math.random().toString(36).slice(2, 8),
      medicamentoId: med.id,
      medicamentoNome: med.nome,
      usuarioId: state.user?.id || 'usr-1',
      usuarioNome: state.user?.nome || 'Sistema',
      tipo: body.tipo,
      quantidade: qtd,
      saldoAnterior: prev,
      saldoPosterior: next,
      observacao: body.observacao || '',
      dataMovimentacao: new Date().toISOString().slice(0, 19)
    };
    db.movimentacoes.unshift(mov);
    saveLocalDb(db);
    return { movimentacao: mov };
  }

  if (method === 'POST' && path === '/api/receitas') {
    const pac = db.usuarios.find(u => u.id === body.pacienteId) || db.usuarios[2];
    const med = db.medicamentos.find(m => m.id === body.medicamentoId);
    const doc = db.usuarios.find(u => u.id === body.medicoId) || db.usuarios[1];
    const rec = {
      id: 'rec-' + Math.random().toString(36).slice(2, 8),
      codigoReceita: 'REC-2026-' + String(db.receitas.length + 1).padStart(3, '0'),
      medicoId: doc.id,
      medicoNome: doc.nome,
      pacienteId: pac.id,
      pacienteNome: pac.nome,
      medicamentoId: med.id,
      medicamentoNome: med.nome,
      quantidadePrescrita: Number(body.quantidadePrescrita),
      posologia: body.posologia,
      dataEmissao: new Date().toISOString().slice(0, 10),
      dataValidade: new Date(Date.now() + Number(body.diasValidade || 10) * 86400000).toISOString().slice(0, 10),
      status: 'PENDENTE'
    };
    db.receitas.unshift(rec);
    saveLocalDb(db);
    return { receita: rec };
  }

  if (method === 'POST' && path.endsWith('/dispensar')) {
    const id = path.split('/')[3];
    const rec = db.receitas.find(r => r.id === id);
    if (!rec) throw new Error('Receita não encontrada.');
    if (rec.status !== 'PENDENTE') throw new Error('Receita já foi processada.');
    offlineRouter('/api/movimentacoes', 'POST', {
      medicamentoId: rec.medicamentoId,
      tipo: 'SAIDA',
      quantidade: rec.quantidadePrescrita,
      observacao: `Dispensação da receita ${rec.codigoReceita} (${rec.pacienteNome})`
    });
    const refreshed = getLocalDb();
    const target = refreshed.receitas.find(r => r.id === id);
    target.status = 'DISPENSADA';
    saveLocalDb(refreshed);
    return { receita: target };
  }

  if (method === 'POST' && path === '/api/alarmes') {
    const med = db.medicamentos.find(m => m.id === body.medicamentoId);
    const alm = {
      id: 'alm-' + Math.random().toString(36).slice(2, 8),
      pacienteId: body.pacienteId || 'usr-3',
      medicamentoId: med.id,
      medicamentoNome: med.nome,
      horario: body.horario,
      dosagemInstrucao: body.dosagemInstrucao,
      ativo: true,
      tomadoHoje: false,
      ultimaConfirmacao: ''
    };
    db.alarmes.push(alm);
    saveLocalDb(db);
    return { alarme: alm };
  }

  if (method === 'POST' && path.endsWith('/toggle')) {
    const id = path.split('/')[3];
    const alm = db.alarmes.find(a => a.id === id);
    alm.tomadoHoje = !alm.tomadoHoje;
    alm.ultimaConfirmacao = alm.tomadoHoje ? new Date().toISOString().slice(0, 16).replace('T', ' ') : '';
    saveLocalDb(db);
    return { alarme: alm };
  }

  if (method === 'DELETE' && path.startsWith('/api/alarmes/')) {
    const id = path.split('/').pop();
    db.alarmes = db.alarmes.filter(a => a.id !== id);
    saveLocalDb(db);
    return { removido: true };
  }

  return {};
}

function showToast(msg, isError = false) {
  const container = document.getElementById('toast-container');
  const el = document.createElement('div');
  el.className = 'toast' + (isError ? ' error' : '');
  el.textContent = msg;
  container.appendChild(el);
  setTimeout(() => el.remove(), 3500);
}

function updateConnectionPill() {
  const pill = document.getElementById('connection-mode-pill');
  const text = document.getElementById('connection-mode-text');
  if (state.offlineMode) {
    pill.classList.add('offline');
    text.textContent = 'Modo Demo Local';
  } else {
    pill.classList.remove('offline');
    text.textContent = 'API Backend Ativa';
  }
}

async function refreshAllData() {
  const [usersRes, medsRes, movsRes, recsRes, alarmsRes] = await Promise.all([
    apiRequest('/api/usuarios'),
    apiRequest('/api/medicamentos'),
    apiRequest('/api/movimentacoes'),
    apiRequest('/api/receitas'),
    apiRequest('/api/alarmes')
  ]);
  state.usuarios = usersRes.usuarios || [];
  state.medicamentos = medsRes.medicamentos || [];
  state.movimentacoes = movsRes.movimentacoes || [];
  state.receitas = recsRes.receitas || [];
  state.alarmes = alarmsRes.alarmes || [];
  updateConnectionPill();
  renderAll();
}

function renderAll() {
  renderDashboard();
  renderMedications();
  renderMovements();
  renderReceitas();
  renderAlarmes();
  populateSelects();
}

function renderDashboard() {
  const totalMeds = state.medicamentos.length;
  const totalUnits = state.medicamentos.reduce((acc, m) => acc + m.quantidadeAtual, 0);
  const lowStock = state.medicamentos.filter(m => m.estoqueBaixo);
  const nearExp = state.medicamentos.filter(m => m.proximoVencimento);
  const pendingRecs = state.receitas.filter(r => r.status === 'PENDENTE').length;
  const activeAlarms = state.alarmes.filter(a => a.ativo).length;

  document.getElementById('kpi-grid').innerHTML = `
    <div class="kpi-card teal">
      <div class="kpi-label">Itens Cadastrados</div>
      <div class="kpi-value">${totalMeds}</div>
      <div class="kpi-foot">${totalUnits} unidades totais</div>
    </div>
    <div class="kpi-card warn">
      <div class="kpi-label">Alertas de Estoque Baixo</div>
      <div class="kpi-value">${lowStock.length}</div>
      <div class="kpi-foot">Abaixo ou igual ao mínimo</div>
    </div>
    <div class="kpi-card amber">
      <div class="kpi-label">Vencimento Próximo (60d)</div>
      <div class="kpi-value">${nearExp.length}</div>
      <div class="kpi-foot">Priorizar giro FEFO</div>
    </div>
    <div class="kpi-card blue">
      <div class="kpi-label">Receitas Pendentes</div>
      <div class="kpi-value">${pendingRecs}</div>
      <div class="kpi-foot">${activeAlarms} alarmes de dose ativos</div>
    </div>
  `;

  document.getElementById('stock-bars-container').innerHTML = state.medicamentos.map(m => {
    const refMax = Math.max(m.estoqueMinimo * 3, m.quantidadeAtual, 1);
    const pct = Math.min(100, Math.round((m.quantidadeAtual / refMax) * 100));
    const fillClass = m.estoqueBaixo ? 'low' : (m.quantidadeAtual < m.estoqueMinimo * 1.4 ? 'warn' : '');
    return `
      <div class="stock-bar-item">
        <div class="stock-bar-head">
          <span>${m.nome} <small class="muted">(${m.localizacao})</small></span>
          <span>${m.quantidadeAtual} / mín. ${m.estoqueMinimo} ${m.unidadeMedida}</span>
        </div>
        <div class="progress-track">
          <div class="progress-fill ${fillClass}" style="width:${pct}%"></div>
        </div>
      </div>
    `;
  }).join('');

  const alertsHtml = [];
  lowStock.forEach(m => {
    alertsHtml.push(`
      <div class="alert-card danger">
        <div>
          <strong>${m.nome}</strong>
          <div class="muted">Saldo: ${m.quantidadeAtual} ${m.unidadeMedida} (Mínimo: ${m.estoqueMinimo})</div>
        </div>
        <button class="btn btn-sm btn-outline" onclick="quickMovement('${m.id}', 'ENTRADA', 30)">+ Repor 30</button>
      </div>
    `);
  });
  nearExp.forEach(m => {
    alertsHtml.push(`
      <div class="alert-card warning">
        <div>
          <strong>${m.nome} • Lote ${m.lote}</strong>
          <div class="muted">Validade: ${m.dataValidade}</div>
        </div>
        <span class="badge badge-warn">Vence em breve</span>
      </div>
    `);
  });
  document.getElementById('alerts-list').innerHTML = alertsHtml.length
    ? alertsHtml.join('')
    : '<p class="muted">Nenhum alerta crítico no momento.</p>';

  const recent = state.movimentacoes.slice(0, 5);
  document.getElementById('recent-movements').innerHTML = buildMovementsTable(recent);
}

function renderMedications() {
  const search = document.getElementById('med-search').value.trim().toLowerCase();
  const cat = document.getElementById('med-category-filter').value;
  const alertsOnly = document.getElementById('med-alerts-only').checked;

  const categories = [...new Set(state.medicamentos.map(m => m.categoria))].sort();
  const catSelect = document.getElementById('med-category-filter');
  const currentCat = catSelect.value;
  catSelect.innerHTML = '<option value="">Todas as categorias</option>' +
    categories.map(c => `<option value="${c}">${c}</option>`).join('');
  catSelect.value = currentCat;

  const filtered = state.medicamentos.filter(m => {
    const matchesText = !search ||
      m.nome.toLowerCase().includes(search) ||
      m.principioAtivo.toLowerCase().includes(search) ||
      m.codigoBarras.toLowerCase().includes(search) ||
      m.lote.toLowerCase().includes(search);
    const matchesCat = !cat || m.categoria === cat;
    const matchesAlert = !alertsOnly || m.estoqueBaixo || m.proximoVencimento;
    return matchesText && matchesCat && matchesAlert;
  });

  document.getElementById('medications-table-wrap').innerHTML = `
    <table>
      <thead>
        <tr>
          <th>Medicamento</th>
          <th>Categoria / Local</th>
          <th>Lote &amp; Validade</th>
          <th>Saldo</th>
          <th>Status</th>
          <th>Ações Rápidas</th>
        </tr>
      </thead>
      <tbody>
        ${filtered.map(m => `
          <tr>
            <td>
              <strong>${m.nome}</strong>
              <div class="muted">${m.principioAtivo} • EAN ${m.codigoBarras}</div>
            </td>
            <td>
              <div>${m.categoria} ${m.controlado ? '<span class="badge badge-blue">Controlado</span>' : ''}</div>
              <small class="muted">${m.localizacao} • ${m.fabricante}</small>
            </td>
            <td>
              <div>${m.lote}</div>
              <small class="muted">Val: ${m.dataValidade}</small>
            </td>
            <td>
              <strong>${m.quantidadeAtual}</strong> <small class="muted">${m.unidadeMedida}</small>
              <div class="muted">Mín: ${m.estoqueMinimo}</div>
            </td>
            <td>
              ${m.estoqueBaixo ? '<span class="badge badge-danger">Estoque Baixo</span>' : '<span class="badge badge-ok">Normal</span>'}
              ${m.proximoVencimento ? ' <span class="badge badge-warn">Validade</span>' : ''}
            </td>
            <td>
              <div class="row-actions">
                <button class="btn btn-sm btn-outline" onclick="quickMovement('${m.id}', 'ENTRADA', 10)">+10</button>
                <button class="btn btn-sm btn-outline" onclick="quickMovement('${m.id}', 'SAIDA', 5)">-5</button>
                <button class="btn btn-sm btn-danger-outline" onclick="deleteMed('${m.id}', '${m.nome}')">Excluir</button>
              </div>
            </td>
          </tr>
        `).join('')}
      </tbody>
    </table>
  `;
}

function buildMovementsTable(list) {
  if (!list.length) return '<p class="muted">Nenhuma movimentação registrada.</p>';
  return `
    <table>
      <thead>
        <tr>
          <th>Data/Hora</th>
          <th>Medicamento</th>
          <th>Tipo</th>
          <th>Qtd</th>
          <th>Saldo</th>
          <th>Responsável &amp; Obs</th>
        </tr>
      </thead>
      <tbody>
        ${list.map(mv => `
          <tr>
            <td><small>${mv.dataMovimentacao.replace('T', ' ')}</small></td>
            <td><strong>${mv.medicamentoNome}</strong></td>
            <td><span class="badge ${mv.tipo === 'ENTRADA' ? 'badge-ok' : 'badge-warn'}">${mv.tipo}</span></td>
            <td><strong>${mv.quantidade}</strong></td>
            <td>${mv.saldoAnterior} → <strong>${mv.saldoPosterior}</strong></td>
            <td>
              <div>${mv.usuarioNome}</div>
              <small class="muted">${mv.observacao}</small>
            </td>
          </tr>
        `).join('')}
      </tbody>
    </table>
  `;
}

function renderMovements() {
  document.getElementById('movements-table-wrap').innerHTML = buildMovementsTable(state.movimentacoes);
}

function renderReceitas() {
  document.getElementById('receitas-list').innerHTML = state.receitas.map(r => `
    <div class="receita-card">
      <div>
        <div style="display:flex;align-items:center;gap:0.5rem;margin-bottom:0.25rem;">
          <strong>${r.codigoReceita}</strong>
          <span class="badge ${r.status === 'DISPENSADA' ? 'badge-ok' : 'badge-warn'}">${r.status}</span>
        </div>
        <div><strong>${r.medicamentoNome}</strong> — ${r.quantidadePrescrita} unid.</div>
        <div class="muted">Paciente: ${r.pacienteNome} • Médico: ${r.medicoNome}</div>
        <div class="muted">Posologia: ${r.posologia} (Validade: ${r.dataValidade})</div>
      </div>
      <div>
        ${r.status === 'PENDENTE'
          ? `<button class="btn btn-sm btn-primary" onclick="dispensarReceita('${r.id}')">Dispensar &amp; Baixar Estoque</button>`
          : '<span class="muted">Baixa realizada</span>'}
      </div>
    </div>
  `).join('');
}

function renderAlarmes() {
  const sorted = [...state.alarmes].sort((a, b) => a.horario.localeCompare(b.horario));
  document.getElementById('alarmes-list').innerHTML = sorted.map(a => `
    <div class="alarme-card ${a.tomadoHoje ? 'taken' : ''}">
      <div style="display:flex;align-items:center;gap:1rem;">
        <div class="alarme-time">${a.horario}</div>
        <div>
          <strong>${a.medicamentoNome}</strong>
          <div class="muted">${a.dosagemInstrucao}</div>
          ${a.ultimaConfirmacao ? `<small class="muted">Confirmado em: ${a.ultimaConfirmacao}</small>` : ''}
        </div>
      </div>
      <div class="row-actions">
        <button class="btn btn-sm ${a.tomadoHoje ? 'btn-outline' : 'btn-primary'}" onclick="toggleAlarme('${a.id}')">
          ${a.tomadoHoje ? '✓ Tomado Hoje' : 'Marcar Dose Tomada'}
        </button>
        <button class="btn btn-sm btn-danger-outline" onclick="deleteAlarme('${a.id}')">Remover</button>
      </div>
    </div>
  `).join('');
}

function populateSelects() {
  const medOptions = state.medicamentos
    .map(m => `<option value="${m.id}">${m.nome} (Saldo: ${m.quantidadeAtual})</option>`)
    .join('');
  ['mov-med-id', 'rec-med', 'alm-med'].forEach(id => {
    const el = document.getElementById(id);
    const prev = el.value;
    el.innerHTML = medOptions;
    if (prev) el.value = prev;
  });

  const pacientes = state.usuarios.filter(u => u.perfil === 'PACIENTE');
  document.getElementById('rec-paciente').innerHTML = (pacientes.length ? pacientes : state.usuarios)
    .map(u => `<option value="${u.id}">${u.nome}</option>`).join('');
}

window.quickMovement = async (medicamentoId, tipo, quantidade) => {
  try {
    await apiRequest('/api/movimentacoes', 'POST', {
      medicamentoId,
      tipo,
      quantidade,
      observacao: tipo === 'ENTRADA' ? 'Reposição rápida via painel' : 'Saída rápida via catálogo',
      usuarioId: state.user?.id
    });
    showToast(`Movimentação (${tipo} ${quantidade}) registrada com sucesso!`);
    await refreshAllData();
  } catch (err) {
    showToast(err.message, true);
  }
};

window.deleteMed = async (id, nome) => {
  if (!confirm(`Deseja remover "${nome}" do catálogo?`)) return;
  try {
    await apiRequest(`/api/medicamentos/${id}`, 'DELETE');
    showToast(`Medicamento "${nome}" removido.`);
    await refreshAllData();
  } catch (err) {
    showToast(err.message, true);
  }
};

window.dispensarReceita = async (id) => {
  try {
    await apiRequest(`/api/receitas/${id}/dispensar`, 'POST', { usuarioId: state.user?.id });
    showToast('Receita dispensada e estoque atualizado!');
    await refreshAllData();
  } catch (err) {
    showToast(err.message, true);
  }
};

window.toggleAlarme = async (id) => {
  try {
    await apiRequest(`/api/alarmes/${id}/toggle`, 'POST', {});
    showToast('Status da dose atualizado!');
    await refreshAllData();
  } catch (err) {
    showToast(err.message, true);
  }
};

window.deleteAlarme = async (id) => {
  try {
    await apiRequest(`/api/alarmes/${id}`, 'DELETE');
    showToast('Alarme removido.');
    await refreshAllData();
  } catch (err) {
    showToast(err.message, true);
  }
};

function switchTab(tabId) {
  document.querySelectorAll('.nav-item').forEach(btn => btn.classList.toggle('active', btn.dataset.tab === tabId));
  document.querySelectorAll('.tab-panel').forEach(p => p.classList.toggle('active', p.id === `tab-${tabId}`));
  const [title, sub] = TAB_TITLES[tabId] || ['MedStock', ''];
  document.getElementById('page-title').textContent = title;
  document.getElementById('page-subtitle').textContent = sub;
}

async function performLogin(email, senha) {
  const errBox = document.getElementById('login-error');
  errBox.classList.add('hidden');
  try {
    const res = await apiRequest('/api/auth/login', 'POST', { email, senha });
    state.user = res.usuario;
    document.getElementById('login-view').classList.add('hidden');
    document.getElementById('app-shell').classList.remove('hidden');

    document.getElementById('sidebar-user-name').textContent = state.user.nome;
    document.getElementById('sidebar-user-role').textContent = state.user.perfilDescricao || state.user.perfil;
    document.getElementById('sidebar-avatar').textContent = state.user.nome.charAt(0).toUpperCase();

    await refreshAllData();
    if (state.user.perfil === 'PACIENTE') switchTab('alarmes');
    else if (state.user.perfil === 'MEDICO') switchTab('receitas');
    else switchTab('dashboard');
    showToast(`Bem-vindo(a), ${state.user.nome}!`);
  } catch (err) {
    errBox.textContent = err.message;
    errBox.classList.remove('hidden');
  }
}

document.addEventListener('DOMContentLoaded', () => {
  setInterval(() => {
    document.getElementById('live-clock').textContent = new Date().toLocaleTimeString('pt-BR');
  }, 1000);

  document.getElementById('login-form').addEventListener('submit', e => {
    e.preventDefault();
    performLogin(
      document.getElementById('login-email').value,
      document.getElementById('login-password').value
    );
  });

  document.querySelectorAll('.quick-btn').forEach(btn => {
    btn.addEventListener('click', () => performLogin(btn.dataset.email, '123456'));
  });

  document.getElementById('logout-btn').addEventListener('click', () => {
    state.user = null;
    document.getElementById('app-shell').classList.add('hidden');
    document.getElementById('login-view').classList.remove('hidden');
  });

  document.querySelectorAll('.nav-item').forEach(btn => {
    btn.addEventListener('click', () => switchTab(btn.dataset.tab));
  });

  document.querySelectorAll('[data-goto]').forEach(btn => {
    btn.addEventListener('click', () => switchTab(btn.dataset.goto));
  });

  ['med-search', 'med-category-filter', 'med-alerts-only'].forEach(id => {
    document.getElementById(id).addEventListener('input', renderMedications);
    document.getElementById(id).addEventListener('change', renderMedications);
  });

  const modal = document.getElementById('modal-new-med');
  const closeModal = () => modal.classList.add('hidden');
  document.getElementById('btn-open-new-med').addEventListener('click', () => modal.classList.remove('hidden'));
  document.getElementById('btn-close-med-modal').addEventListener('click', closeModal);
  document.getElementById('btn-cancel-med-modal').addEventListener('click', closeModal);

  document.getElementById('new-med-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      await apiRequest('/api/medicamentos', 'POST', {
        nome: document.getElementById('nm-nome').value,
        principioAtivo: document.getElementById('nm-principio').value,
        codigoBarras: document.getElementById('nm-codigo').value,
        categoria: document.getElementById('nm-categoria').value,
        dosagem: document.getElementById('nm-dosagem').value,
        fabricante: document.getElementById('nm-fabricante').value,
        lote: document.getElementById('nm-lote').value,
        dataValidade: document.getElementById('nm-validade').value,
        quantidadeAtual: Number(document.getElementById('nm-qtd').value),
        estoqueMinimo: Number(document.getElementById('nm-min').value),
        unidadeMedida: document.getElementById('nm-unidade').value,
        localizacao: document.getElementById('nm-local').value,
        controlado: document.getElementById('nm-controlado').checked,
        usuarioId: state.user?.id
      });
      e.target.reset();
      closeModal();
      showToast('Medicamento cadastrado no estoque!');
      await refreshAllData();
    } catch (err) {
      showToast(err.message, true);
    }
  });

  document.getElementById('movement-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      await apiRequest('/api/movimentacoes', 'POST', {
        medicamentoId: document.getElementById('mov-med-id').value,
        tipo: document.getElementById('mov-type').value,
        quantidade: Number(document.getElementById('mov-qty').value),
        observacao: document.getElementById('mov-obs').value,
        usuarioId: state.user?.id
      });
      document.getElementById('mov-obs').value = '';
      showToast('Movimentação registrada com sucesso!');
      await refreshAllData();
    } catch (err) {
      showToast(err.message, true);
    }
  });

  document.getElementById('receita-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      const medico = state.usuarios.find(u => u.perfil === 'MEDICO') || state.user;
      await apiRequest('/api/receitas', 'POST', {
        medicoId: state.user?.perfil === 'MEDICO' ? state.user.id : medico?.id,
        pacienteId: document.getElementById('rec-paciente').value,
        medicamentoId: document.getElementById('rec-med').value,
        quantidadePrescrita: Number(document.getElementById('rec-qty').value),
        diasValidade: Number(document.getElementById('rec-validade').value),
        posologia: document.getElementById('rec-posologia').value
      });
      document.getElementById('rec-posologia').value = '';
      showToast('Receita emitida com sucesso!');
      await refreshAllData();
    } catch (err) {
      showToast(err.message, true);
    }
  });

  document.getElementById('alarme-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      await apiRequest('/api/alarmes', 'POST', {
        pacienteId: state.user?.perfil === 'PACIENTE' ? state.user.id : 'usr-3',
        medicamentoId: document.getElementById('alm-med').value,
        horario: document.getElementById('alm-horario').value,
        dosagemInstrucao: document.getElementById('alm-instrucao').value
      });
      document.getElementById('alm-instrucao').value = '';
      showToast('Alarme de dose criado!');
      await refreshAllData();
    } catch (err) {
      showToast(err.message, true);
    }
  });
});
