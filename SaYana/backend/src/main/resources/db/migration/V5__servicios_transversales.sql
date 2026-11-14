CREATE TABLE notificacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    mensaje VARCHAR(300) NOT NULL,
    leida BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    INDEX idx_notificacion_usuario (usuario_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE comprobante (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    serie VARCHAR(10) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    concepto VARCHAR(200) NOT NULL,
    monto DECIMAL(10, 2) NOT NULL,
    moneda VARCHAR(3) NOT NULL DEFAULT 'PEN',
    estado VARCHAR(20) NOT NULL DEFAULT 'EMITIDO',
    emitido_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_comprobante_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    INDEX idx_comprobante_usuario (usuario_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO notificacion (id, usuario_id, tipo, mensaje, leida, creado_en) VALUES
    (1, 4, 'EXPEDIENTE', 'Tu solicitud UNMSM-20260001234 pasó al estado EN REVISIÓN.', FALSE, NOW(6) - INTERVAL 2 DAY),
    (2, 4, 'PAGO', 'Se confirmó tu pago de S/ 15.00 (Boleta B001-00000123).', TRUE, NOW(6) - INTERVAL 5 DAY),
    (3, 3, 'INCIDENCIA', 'Se te asignó la incidencia #12 (aula 204).', FALSE, NOW(6) - INTERVAL 1 DAY);

INSERT INTO comprobante (id, usuario_id, tipo, serie, numero, concepto, monto, moneda, estado, emitido_en) VALUES
    (1, 4, 'BOLETA', 'B001', '00000123', 'Historial académico', 15.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 5 DAY),
    (2, 4, 'BOLETA', 'B001', '00000124', 'Carpeta título profesional', 672.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 2 DAY),
    (3, 5, 'FACTURA', 'F001', '00000045', 'Servicio de capacitación', 1180.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 3 DAY);
