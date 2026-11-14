ALTER TABLE kipu_tramite
    ADD COLUMN requiere_documento_resultado BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN nombre_documento_resultado VARCHAR(160) NULL;

CREATE TABLE kipu_documento_resultado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    nombre VARCHAR(160) NOT NULL,
    descripcion VARCHAR(400) NULL,
    archivo VARCHAR(255) NOT NULL,
    archivo_nombre VARCHAR(255) NOT NULL,
    subido_por BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_resultado_solicitud FOREIGN KEY (solicitud_id) REFERENCES kipu_solicitud (id),
    CONSTRAINT fk_kipu_resultado_usuario FOREIGN KEY (subido_por) REFERENCES usuario (id),
    INDEX idx_kipu_resultado_solicitud (solicitud_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

UPDATE kipu_tramite
SET requiere_documento_resultado = TRUE,
    nombre_documento_resultado = 'Carta de presentación'
WHERE codigo IN ('CAR-PRE', 'CAR-PRAC');
