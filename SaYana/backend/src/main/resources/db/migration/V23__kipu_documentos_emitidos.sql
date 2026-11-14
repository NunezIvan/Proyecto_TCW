-- Documento final emitido al aprobar una solicitud

CREATE TABLE kipu_documento_emitido (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    archivo VARCHAR(255) NOT NULL,
    archivo_nombre VARCHAR(255) NOT NULL,
    codigo_verificacion VARCHAR(40) NOT NULL,
    emitido_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_kipu_doc_codigo UNIQUE (codigo_verificacion),
    CONSTRAINT uq_kipu_doc_solicitud UNIQUE (solicitud_id),
    CONSTRAINT fk_kipu_doc_solicitud FOREIGN KEY (solicitud_id) REFERENCES kipu_solicitud (id),
    INDEX idx_kipu_doc_solicitud (solicitud_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
