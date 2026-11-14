CREATE TABLE tipo_documento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_tipo_documento_codigo UNIQUE (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE persona (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tipo VARCHAR(10) NOT NULL,
    tipo_documento_id BIGINT NOT NULL,
    numero_documento VARCHAR(20) NOT NULL,
    nombres VARCHAR(120) NULL,
    apellidos VARCHAR(120) NULL,
    razon_social VARCHAR(200) NULL,
    representante_legal VARCHAR(200) NULL,
    correo VARCHAR(150) NOT NULL,
    telefono VARCHAR(20) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_persona_tipo_documento FOREIGN KEY (tipo_documento_id) REFERENCES tipo_documento (id),
    CONSTRAINT uq_persona_documento UNIQUE (tipo_documento_id, numero_documento)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE organizacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    persona_juridica_id BIGINT NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    tipo VARCHAR(20) NOT NULL DEFAULT 'EMPRESA',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_organizacion_persona FOREIGN KEY (persona_juridica_id) REFERENCES persona (id),
    CONSTRAINT uq_organizacion_persona UNIQUE (persona_juridica_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    persona_id BIGINT NOT NULL,
    correo VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    perfil_institucional VARCHAR(30) NULL,
    organizacion_id BIGINT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acceso DATETIME(6) NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_usuario_persona FOREIGN KEY (persona_id) REFERENCES persona (id),
    CONSTRAINT fk_usuario_organizacion FOREIGN KEY (organizacion_id) REFERENCES organizacion (id),
    CONSTRAINT uq_usuario_persona UNIQUE (persona_id),
    CONSTRAINT uq_usuario_correo UNIQUE (correo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE rol (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(200) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_rol_codigo UNIQUE (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE usuario_rol (
    usuario_id BIGINT NOT NULL,
    rol_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, rol_id),
    CONSTRAINT fk_usuario_rol_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_usuario_rol_rol FOREIGN KEY (rol_id) REFERENCES rol (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE sesion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    token_jti VARCHAR(64) NOT NULL,
    emitido_en DATETIME(6) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    revocado BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT fk_sesion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT uq_sesion_jti UNIQUE (token_jti)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE auditoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NULL,
    accion VARCHAR(60) NOT NULL,
    entidad VARCHAR(60) NOT NULL,
    entidad_id VARCHAR(60) NULL,
    detalle VARCHAR(1000) NULL,
    ip VARCHAR(45) NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_auditoria_creado_en (creado_en),
    INDEX idx_auditoria_usuario (usuario_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
