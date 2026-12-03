CREATE TABLE resena (
    id BIGINT NOT NULL AUTO_INCREMENT,
    modulo VARCHAR(10) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    referencia_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    calificacion TINYINT NOT NULL,
    comentario VARCHAR(500) NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_resena_modulo CHECK (modulo IN ('KIPU', 'KANCHA')),
    CONSTRAINT chk_resena_tipo CHECK (tipo IN ('SOLICITUD', 'RESERVA', 'INCIDENCIA')),
    CONSTRAINT chk_resena_calificacion CHECK (calificacion BETWEEN 1 AND 5),
    CONSTRAINT fk_resena_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT uq_resena_unica UNIQUE (modulo, tipo, referencia_id, usuario_id),
    INDEX idx_resena_referencia (modulo, tipo, referencia_id),
    INDEX idx_resena_usuario (usuario_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
