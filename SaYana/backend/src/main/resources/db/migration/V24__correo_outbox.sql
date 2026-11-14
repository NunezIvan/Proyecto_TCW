-- Outbox de correos simulados para las notificaciones del ecosistema

CREATE TABLE correo_outbox (
    id BIGINT NOT NULL AUTO_INCREMENT,
    destinatario VARCHAR(150) NOT NULL,
    asunto VARCHAR(200) NOT NULL,
    cuerpo VARCHAR(600) NOT NULL,
    subsistema VARCHAR(20) NULL,
    referencia_tipo VARCHAR(30) NULL,
    referencia_id BIGINT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    enviado BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    INDEX idx_correo_outbox_destinatario (destinatario),
    INDEX idx_correo_outbox_enviado (enviado)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
