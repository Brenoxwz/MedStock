-- ============================================================================
-- MedStock UNIFAN - Esquema Relacional do Banco de Dados
-- Disciplina: Engenharia de Software II | Prof. Cláudio | Turma: ESN3/2026-2
-- Compatível com PostgreSQL / MySQL 8+ / SQLite (com ajustes mínimos de tipo)
-- ============================================================================

CREATE TABLE usuarios (
    id              VARCHAR(36) PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    email           VARCHAR(120) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(30)  NOT NULL CHECK (perfil IN ('ADMIN_FARMACIA', 'MEDICO', 'PACIENTE')),
    registro_crm    VARCHAR(30),
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE medicamentos (
    id                  VARCHAR(36) PRIMARY KEY,
    codigo_barras       VARCHAR(40)  NOT NULL UNIQUE,
    nome                VARCHAR(120) NOT NULL,
    principio_ativo     VARCHAR(120) NOT NULL,
    categoria           VARCHAR(60)  NOT NULL,
    dosagem             VARCHAR(50)  NOT NULL,
    fabricante          VARCHAR(100) NOT NULL,
    lote                VARCHAR(40)  NOT NULL,
    data_validade       DATE         NOT NULL,
    quantidade_atual    INT          NOT NULL DEFAULT 0 CHECK (quantidade_atual >= 0),
    estoque_minimo      INT          NOT NULL DEFAULT 10 CHECK (estoque_minimo >= 0),
    unidade_medida      VARCHAR(30)  NOT NULL DEFAULT 'Comprimidos',
    localizacao         VARCHAR(60)  NOT NULL,
    controlado          BOOLEAN      NOT NULL DEFAULT FALSE,
    atualizado_em       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE movimentacoes_estoque (
    id                  VARCHAR(36) PRIMARY KEY,
    medicamento_id      VARCHAR(36) NOT NULL,
    usuario_id          VARCHAR(36) NOT NULL,
    tipo                VARCHAR(25) NOT NULL CHECK (tipo IN ('ENTRADA', 'SAIDA', 'AJUSTE', 'DESCARTE_VENCIDO')),
    quantidade          INT         NOT NULL CHECK (quantidade > 0),
    saldo_anterior      INT         NOT NULL,
    saldo_posterior     INT         NOT NULL,
    observacao          VARCHAR(255),
    data_movimentacao   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicamento_id) REFERENCES medicamentos(id),
    FOREIGN KEY (usuario_id)     REFERENCES usuarios(id)
);

CREATE TABLE receitas (
    id              VARCHAR(36) PRIMARY KEY,
    codigo_receita  VARCHAR(30)  NOT NULL UNIQUE,
    medico_id       VARCHAR(36)  NOT NULL,
    paciente_id     VARCHAR(36)  NOT NULL,
    medicamento_id  VARCHAR(36)  NOT NULL,
    quantidade_prescrita INT     NOT NULL CHECK (quantidade_prescrita > 0),
    posologia       VARCHAR(200) NOT NULL,
    data_emissao    DATE         NOT NULL,
    data_validade   DATE         NOT NULL,
    status          VARCHAR(20)  NOT NULL CHECK (status IN ('PENDENTE', 'DISPENSADA', 'CANCELADA')),
    FOREIGN KEY (medico_id)      REFERENCES usuarios(id),
    FOREIGN KEY (paciente_id)    REFERENCES usuarios(id),
    FOREIGN KEY (medicamento_id) REFERENCES medicamentos(id)
);

CREATE TABLE alarmes_doses (
    id              VARCHAR(36) PRIMARY KEY,
    paciente_id     VARCHAR(36)  NOT NULL,
    medicamento_id  VARCHAR(36)  NOT NULL,
    horario         VARCHAR(10)  NOT NULL,
    dosagem_instrucao VARCHAR(120) NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    tomado_hoje     BOOLEAN      NOT NULL DEFAULT FALSE,
    ultima_confirmacao VARCHAR(30),
    FOREIGN KEY (paciente_id)    REFERENCES usuarios(id),
    FOREIGN KEY (medicamento_id) REFERENCES medicamentos(id)
);

-- Dados iniciais (Seed)
INSERT INTO usuarios (id, nome, email, senha_hash, perfil, registro_crm) VALUES
('usr-1', 'Ana Paula Souza (Farmacêutica)', 'farmacia@unifan.edu.br', '123456', 'ADMIN_FARMACIA', 'CRF-GO 8412'),
('usr-2', 'Dr. Carlos Eduardo Mendes', 'medico@unifan.edu.br', '123456', 'MEDICO', 'CRM-GO 19450'),
('usr-3', 'Lucas Ferreira Lima', 'paciente@unifan.edu.br', '123456', 'PACIENTE', NULL);

INSERT INTO medicamentos (id, codigo_barras, nome, principio_ativo, categoria, dosagem, fabricante, lote, data_validade, quantidade_atual, estoque_minimo, unidade_medida, localizacao, controlado) VALUES
('med-1', '7891000100011', 'Amoxicilina 500mg', 'Amoxicilina Tri-hidratada', 'Antibiótico', '500 mg', 'Medley', 'LOT-2026-A1', '2027-06-15', 140, 40, 'Cápsulas', 'Prateleira A-01', TRUE),
('med-2', '7891000100028', 'Dipirona Sódica 500mg', 'Dipirona Monoidratada', 'Analgésico', '500 mg', 'EMS', 'LOT-2026-B4', '2027-11-30', 280, 60, 'Comprimidos', 'Prateleira B-02', FALSE),
('med-3', '7891000100035', 'Losartana Potássica 50mg', 'Losartana Potássica', 'Anti-hipertensivo', '50 mg', 'Neo Química', 'LOT-2026-C9', '2027-02-20', 24, 50, 'Comprimidos', 'Prateleira C-04', FALSE),
('med-4', '7891000100042', 'Insulina NPH 100UI/mL', 'Insulina Humana NPH', 'Endócrino', '100 UI/mL', 'Novo Nordisk', 'LOT-2026-R2', '2027-01-10', 12, 20, 'Frascos', 'Geladeira G-01', FALSE),
('med-5', '7891000100059', 'Omeprazol 20mg', 'Omeprazol', 'Gástrico', '20 mg', 'Eurofarma', 'LOT-2026-D7', '2028-03-18', 195, 45, 'Cápsulas', 'Prateleira B-05', FALSE);
