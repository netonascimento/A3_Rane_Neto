INSERT INTO usuario (nome_completo, cpf, email, cargo, perfil, login, senha_hash)
VALUES
    ('Alice Silva', '12345678901', 'alice@example.com', 'Diretora TI', 'ADMINISTRADOR', 'alice', '$2a$10$4XcbkHuHeUbzL/Z1TWdKze8w7O3cu6UytzszbmWzxubUoilT0yG6W'),
    ('Bruno Souza', '23456789012', 'bruno@example.com', 'Gerente Projetos', 'GERENTE', 'bruno', '$2a$10$4XcbkHuHeUbzL/Z1TWdKze8w7O3cu6UytzszbmWzxubUoilT0yG6W'),
    ('Carla Lima', '34567890123', 'carla@example.com', 'Desenvolvedora', 'COLABORADOR', 'carla', '$2a$10$4XcbkHuHeUbzL/Z1TWdKze8w7O3cu6UytzszbmWzxubUoilT0yG6W');

INSERT INTO equipe (nome, descricao)
VALUES
    ('Equipe Backend', 'Responsável pelos serviços e integrações'),
    ('Equipe Frontend', 'Responsável pelas interfaces web');

INSERT INTO projeto (nome, descricao, data_inicio, data_termino_prevista, status, gerente_responsavel_id)
VALUES
    ('Nova Plataforma', 'Plataforma de gestão integrada', DATE '2024-01-15', DATE '2024-06-30', 'EM_ANDAMENTO', 2);

INSERT INTO usuario_equipe (usuario_id, equipe_id, adicionado_por)
VALUES
    (1, 1, 1),
    (2, 1, 1),
    (3, 2, 1);

INSERT INTO projeto_equipe (projeto_id, equipe_id)
VALUES
    (1, 1);
