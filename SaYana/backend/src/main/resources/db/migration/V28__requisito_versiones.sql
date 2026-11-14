-- Historial de versiones de documentos por requisito

CREATE TABLE kipu_solicitud_requisito_version (
    id BIGINT NOT NULL AUTO_INCREMENT,
    requisito_solicitud_id BIGINT NOT NULL,
    archivo VARCHAR(255) NOT NULL,
    archivo_nombre VARCHAR(255) NOT NULL,
    subido_por BIGINT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_version_requisito FOREIGN KEY (requisito_solicitud_id) REFERENCES kipu_solicitud_requisito (id),
    CONSTRAINT fk_kipu_version_usuario FOREIGN KEY (subido_por) REFERENCES usuario (id),
    INDEX idx_kipu_version_requisito (requisito_solicitud_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
