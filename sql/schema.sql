CREATE TABLE usuario (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome_completo   VARCHAR(200)          NOT NULL,
    cpf             CHAR(11)              NOT NULL UNIQUE,
    email           VARCHAR(120)          NOT NULL UNIQUE,
    cargo           VARCHAR(80)           NOT NULL,
    perfil          VARCHAR(20)           NOT NULL,
    login           VARCHAR(40)           NOT NULL UNIQUE,
    senha_hash      VARCHAR(100)          NOT NULL,
    ativo           BOOLEAN               NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP             NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMP             NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ADMINISTRADOR', 'GERENTE', 'COLABORADOR'))
);

CREATE TABLE equipe (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome          VARCHAR(120) NOT NULL UNIQUE,
    descricao     VARCHAR(500),
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE projeto (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome                    VARCHAR(200) NOT NULL UNIQUE,
    descricao               VARCHAR(1000),
    data_inicio             DATE         NOT NULL,
    data_termino_prevista   DATE         NOT NULL,
    status                  VARCHAR(20)  NOT NULL,
    motivo_cancelamento     VARCHAR(400),
    gerente_responsavel_id  BIGINT       NOT NULL,
    criado_em               TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_projeto_status CHECK (status IN ('PLANEJADO', 'EM_ANDAMENTO', 'CONCLUIDO', 'CANCELADO')),
    CONSTRAINT ck_projeto_datas CHECK (data_inicio <= data_termino_prevista),
    CONSTRAINT ck_projeto_motivo_cancelado CHECK (status != 'CANCELADO' OR motivo_cancelamento IS NOT NULL),
    CONSTRAINT fk_projeto_gerente FOREIGN KEY (gerente_responsavel_id) REFERENCES usuario(id)
);

CREATE TABLE usuario_equipe (
    usuario_id     BIGINT NOT NULL,
    equipe_id      BIGINT NOT NULL,
    data_adicao    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    adicionado_por BIGINT NOT NULL,
    ativo          BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (usuario_id, equipe_id),
    CONSTRAINT fk_usuario_equipe_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_usuario_equipe_equipe FOREIGN KEY (equipe_id) REFERENCES equipe(id),
    CONSTRAINT fk_usuario_equipe_adicionado_por FOREIGN KEY (adicionado_por) REFERENCES usuario(id)
);

CREATE TABLE projeto_equipe (
    projeto_id             BIGINT NOT NULL,
    equipe_id              BIGINT NOT NULL,
    data_inicio_vinculo    DATE   NOT NULL DEFAULT CURRENT_DATE,
    PRIMARY KEY (projeto_id, equipe_id),
    CONSTRAINT fk_projeto_equipe_projeto FOREIGN KEY (projeto_id) REFERENCES projeto(id),
    CONSTRAINT fk_projeto_equipe_equipe FOREIGN KEY (equipe_id) REFERENCES equipe(id)
);

CREATE INDEX idx_usuario_perfil ON usuario(perfil);
CREATE INDEX idx_projeto_status ON projeto(status);
