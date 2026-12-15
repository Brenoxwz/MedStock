/**
 * Servidor de visualização instantânea (Node.js) para o MedStock UNIFAN.
 * Espelha exatamente os endpoints REST do backend Java (Main.java / ApiController.java)
 * utilizando o mesmo arquivo data/medstock-db.json e a mesma pasta web/.
 */

const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = process.env.PORT || 8080;
const ROOT_DIR = path.resolve(__dirname, '..');
const DB_PATH = path.join(ROOT_DIR, 'data', 'medstock-db.json');
const WEB_DIR = path.join(ROOT_DIR, 'src', 'main', 'resources', 'web');

const PERFIL_DESC = {
  ADMIN_FARMACIA: 'Farmacêutico / Estoque',
  MEDICO: 'Médico',
  PACIENTE: 'Paciente'
};

function readDb() {
  return JSON.parse(fs.readFileSync(DB_PATH, 'utf8'));
}

function writeDb(db) {
  fs.writeFileSync(DB_PATH, JSON.stringify(db, null, 2), 'utf8');
}

function enrichMed(m) {
  const today = new Date();
  const exp = new Date(`${m.dataValidade}T00:00:00`);
  const diffDays = Math.ceil((exp - today) / (1000 * 60 * 60 * 24));
  return {
    ...m,
    estoqueBaixo: m.quantidadeAtual <= m.estoqueMinimo,
    proximoVencimento: diffDays <= 60,
    vencido: diffDays < 0
  };
}

function publicUser(u) {
  return {
    id: u.id,
    nome: u.nome,
    email: u.email,
    perfil: u.perfil,
    perfilDescricao: PERFIL_DESC[u.perfil] || u.perfil,
    registro: u.registro
  };
}

function sendJson(res, status, payload) {
  const raw = JSON.stringify(payload, null, 2);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type'
  });
  res.end(raw);
}

function parseBody(req) {
  return new Promise((resolve, reject) => {
    let data = '';
    req.on('data', chunk => (data += chunk));
    req.on('end', () => {
      if (!data.trim()) return resolve({});
      try {
        resolve(JSON.parse(data));
      } catch (e) {
        reject(new Error('JSON inválido no corpo da requisição.'));
      }
    });
  });
}

function mimeType(filePath) {
  if (filePath.endsWith('.html')) return 'text/html; charset=utf-8';
  if (filePath.endsWith('.css')) return 'text/css; charset=utf-8';
  if (filePath.endsWith('.js')) return 'application/javascript; charset=utf-8';
  if (filePath.endsWith('.json')) return 'application/json; charset=utf-8';
  if (filePath.endsWith('.svg')) return 'image/svg+xml';
  return 'application/octet-stream';
}

const server = http.createServer(async (req, res) => {
  const urlPath = req.url.split('?')[0];
  const method = req.method.toUpperCase();

  if (method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type'
    });
    return res.end();
  }

  if (urlPath.startsWith('/api/')) {
    try {
      const db = readDb();
      const body = ['POST', 'PUT'].includes(method) ? await parseBody(req) : {};

      if (method === 'POST' && urlPath === '/api/auth/login') {
        const email = String(body.email || '').trim().toLowerCase();
        const user = db.usuarios.find(u => u.email.toLowerCase() === email && u.senha === body.senha);
        if (!user) return sendJson(res, 401, { erro: 'E-mail ou senha inválidos.' });
        return sendJson(res, 200, { usuario: publicUser(user) });
      }

      if (method === 'GET' && urlPath === '/api/dashboard') {
        const meds = db.medicamentos.map(enrichMed);
        return sendJson(res, 200, {
          totalMedicamentos: meds.length,
          totalUnidades: meds.reduce((acc, m) => acc + m.quantidadeAtual, 0),
          alertasEstoqueBaixo: meds.filter(m => m.estoqueBaixo).length,
          alertasValidade: meds.filter(m => m.proximoVencimento).length,
          receitasPendentes: db.receitas.filter(r => r.status === 'PENDENTE').length,
          alarmesAtivos: db.alarmes.filter(a => a.ativo).length
        });
      }

      if (method === 'GET' && urlPath === '/api/usuarios') {
        return sendJson(res, 200, { usuarios: db.usuarios.map(publicUser) });
      }

      if (urlPath === '/api/medicamentos') {
        if (method === 'GET') {
          return sendJson(res, 200, { medicamentos: db.medicamentos.map(enrichMed) });
        }
        if (method === 'POST') {
          const qtd = Number(body.quantidadeAtual || 0);
          const min = Number(body.estoqueMinimo || 0);
          if (!body.nome || !String(body.nome).trim()) throw new Error('O nome do medicamento é obrigatório.');
          if (qtd < 0 || min < 0) throw new Error('Quantidades não podem ser negativas.');

          const novo = {
            id: 'med-' + Math.random().toString(36).slice(2, 10),
            codigoBarras: body.codigoBarras || '',
            nome: body.nome,
            principioAtivo: body.principioAtivo || '',
            categoria: body.categoria || 'Geral',
            dosagem: body.dosagem || '',
            fabricante: body.fabricante || '',
            lote: body.lote || '',
            dataValidade: body.dataValidade || '2027-12-31',
            quantidadeAtual: qtd,
            estoqueMinimo: min,
            unidadeMedida: body.unidadeMedida || 'Comprimidos',
            localizacao: body.localizacao || '',
            controlado: Boolean(body.controlado)
          };
          db.medicamentos.push(novo);
          const op = db.usuarios.find(u => u.id === body.usuarioId) || db.usuarios[0];
          if (qtd > 0) {
            db.movimentacoes.unshift({
              id: 'mov-' + Math.random().toString(36).slice(2, 10),
              medicamentoId: novo.id,
              medicamentoNome: novo.nome,
              usuarioId: op.id,
              usuarioNome: op.nome,
              tipo: 'ENTRADA',
              quantidade: qtd,
              saldoAnterior: 0,
              saldoPosterior: qtd,
              observacao: 'Saldo inicial no cadastro do medicamento',
              dataMovimentacao: new Date().toISOString().slice(0, 19)
            });
          }
          writeDb(db);
          return sendJson(res, 201, { medicamento: enrichMed(novo) });
        }
      }

      if (method === 'DELETE' && urlPath.startsWith('/api/medicamentos/')) {
        const id = urlPath.slice('/api/medicamentos/'.length);
        db.medicamentos = db.medicamentos.filter(m => m.id !== id);
        writeDb(db);
        return sendJson(res, 200, { removido: true });
      }

      if (urlPath === '/api/movimentacoes') {
        if (method === 'GET') {
          return sendJson(res, 200, { movimentacoes: db.movimentacoes });
        }
        if (method === 'POST') {
          const med = db.medicamentos.find(m => m.id === body.medicamentoId);
          if (!med) throw new Error('Medicamento não encontrado.');
          const qtd = Number(body.quantidade);
          if (qtd <= 0) throw new Error('A quantidade deve ser maior que zero.');
          const prev = med.quantidadeAtual;
          let next = prev;

          if (body.tipo === 'ENTRADA') next = prev + qtd;
          else if (body.tipo === 'SAIDA' || body.tipo === 'DESCARTE_VENCIDO') {
            if (prev < qtd) throw new Error(`Estoque insuficiente para ${med.nome}. Disponível: ${prev}`);
            next = prev - qtd;
          } else if (body.tipo === 'AJUSTE') next = qtd;
          else throw new Error('Tipo de movimentação inválido.');

          med.quantidadeAtual = next;
          const op = db.usuarios.find(u => u.id === body.usuarioId) || db.usuarios[0];
          const mov = {
            id: 'mov-' + Math.random().toString(36).slice(2, 10),
            medicamentoId: med.id,
            medicamentoNome: med.nome,
            usuarioId: op.id,
            usuarioNome: op.nome,
            tipo: body.tipo,
            quantidade: qtd,
            saldoAnterior: prev,
            saldoPosterior: next,
            observacao: body.observacao || '',
            dataMovimentacao: new Date().toISOString().slice(0, 19)
          };
          db.movimentacoes.unshift(mov);
          writeDb(db);
          return sendJson(res, 201, { movimentacao: mov });
        }
      }

      if (urlPath === '/api/receitas') {
        if (method === 'GET') return sendJson(res, 200, { receitas: db.receitas });
        if (method === 'POST') {
          const med = db.medicamentos.find(m => m.id === body.medicamentoId);
          const pac = db.usuarios.find(u => u.id === body.pacienteId) || db.usuarios[2];
          const doc = db.usuarios.find(u => u.id === body.medicoId) || db.usuarios[1];
          if (!med) throw new Error('Medicamento não encontrado.');
          const rec = {
            id: 'rec-' + Math.random().toString(36).slice(2, 10),
            codigoReceita: 'REC-2026-' + String(db.receitas.length + 1).padStart(3, '0'),
            medicoId: doc.id,
            medicoNome: doc.nome,
            pacienteId: pac.id,
            pacienteNome: pac.nome,
            medicamentoId: med.id,
            medicamentoNome: med.nome,
            quantidadePrescrita: Number(body.quantidadePrescrita),
            posologia: body.posologia || '',
            dataEmissao: new Date().toISOString().slice(0, 10),
            dataValidade: new Date(Date.now() + Number(body.diasValidade || 10) * 86400000).toISOString().slice(0, 10),
            status: 'PENDENTE'
          };
          db.receitas.unshift(rec);
          writeDb(db);
          return sendJson(res, 201, { receita: rec });
        }
      }

      if (method === 'POST' && urlPath.startsWith('/api/receitas/') && urlPath.endsWith('/dispensar')) {
        const id = urlPath.slice('/api/receitas/'.length, -'/dispensar'.length);
        const rec = db.receitas.find(r => r.id === id);
        if (!rec) throw new Error('Receita não encontrada.');
        if (rec.status !== 'PENDENTE') throw new Error('Receita já foi processada.');
        const med = db.medicamentos.find(m => m.id === rec.medicamentoId);
        if (!med) throw new Error('Medicamento da receita não encontrado.');
        if (med.quantidadeAtual < rec.quantidadePrescrita) {
          throw new Error(`Estoque insuficiente para dispensar ${rec.codigoReceita}. Disponível: ${med.quantidadeAtual}`);
        }
        const prev = med.quantidadeAtual;
        med.quantidadeAtual = prev - rec.quantidadePrescrita;
        const op = db.usuarios.find(u => u.id === body.usuarioId) || db.usuarios[0];
        db.movimentacoes.unshift({
          id: 'mov-' + Math.random().toString(36).slice(2, 10),
          medicamentoId: med.id,
          medicamentoNome: med.nome,
          usuarioId: op.id,
          usuarioNome: op.nome,
          tipo: 'SAIDA',
          quantidade: rec.quantidadePrescrita,
          saldoAnterior: prev,
          saldoPosterior: med.quantidadeAtual,
          observacao: `Dispensação da receita ${rec.codigoReceita} (${rec.pacienteNome})`,
          dataMovimentacao: new Date().toISOString().slice(0, 19)
        });
        rec.status = 'DISPENSADA';
        writeDb(db);
        return sendJson(res, 200, { receita: rec });
      }

      if (urlPath === '/api/alarmes') {
        if (method === 'GET') return sendJson(res, 200, { alarmes: db.alarmes });
        if (method === 'POST') {
          const med = db.medicamentos.find(m => m.id === body.medicamentoId);
          if (!med) throw new Error('Medicamento não encontrado.');
          const alm = {
            id: 'alm-' + Math.random().toString(36).slice(2, 10),
            pacienteId: body.pacienteId || 'usr-3',
            medicamentoId: med.id,
            medicamentoNome: med.nome,
            horario: body.horario,
            dosagemInstrucao: body.dosagemInstrucao || '',
            ativo: true,
            tomadoHoje: false,
            ultimaConfirmacao: ''
          };
          db.alarmes.push(alm);
          writeDb(db);
          return sendJson(res, 201, { alarme: alm });
        }
      }

      if (method === 'POST' && urlPath.startsWith('/api/alarmes/') && urlPath.endsWith('/toggle')) {
        const id = urlPath.slice('/api/alarmes/'.length, -'/toggle'.length);
        const alm = db.alarmes.find(a => a.id === id);
        if (!alm) throw new Error('Alarme não encontrado.');
        alm.tomadoHoje = !alm.tomadoHoje;
        alm.ultimaConfirmacao = alm.tomadoHoje ? new Date().toISOString().slice(0, 16).replace('T', ' ') : '';
        writeDb(db);
        return sendJson(res, 200, { alarme: alm });
      }

      if (method === 'DELETE' && urlPath.startsWith('/api/alarmes/')) {
        const id = urlPath.slice('/api/alarmes/'.length);
        db.alarmes = db.alarmes.filter(a => a.id !== id);
        writeDb(db);
        return sendJson(res, 200, { removido: true });
      }

      return sendJson(res, 404, { erro: 'Rota não encontrada.' });
    } catch (err) {
      return sendJson(res, 400, { erro: err.message });
    }
  }

  const rel = urlPath === '/' ? 'index.html' : urlPath.replace(/^\/+/, '');
  const target = path.normalize(path.join(WEB_DIR, rel));
  if (!target.startsWith(WEB_DIR)) {
    res.writeHead(403);
    return res.end('Acesso negado');
  }

  fs.readFile(target, (err, content) => {
    if (err) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      return res.end('Arquivo não encontrado');
    }
    res.writeHead(200, { 'Content-Type': mimeType(target) });
    res.end(content);
  });
});

server.listen(PORT, () => {
  console.log('============================================================');
  console.log(`  MedStock UNIFAN (Preview Server) rodando em:`);
  console.log(`  http://localhost:${PORT}`);
  console.log('============================================================');
});
