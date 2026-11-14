CREATE TABLE katu_orden (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    codigo VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    subtotal DECIMAL(10, 2) NOT NULL,
    igv DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    moneda VARCHAR(3) NOT NULL DEFAULT 'PEN',
    tipo_comprobante VARCHAR(10) NOT NULL,
    doc_tipo VARCHAR(10) NOT NULL,
    doc_numero VARCHAR(20) NOT NULL,
    cliente_nombre VARCHAR(200) NOT NULL,
    razon_social VARCHAR(200) NULL,
    observacion VARCHAR(200) NULL,
    expira_en DATETIME(6) NOT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    pagado_en DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_katu_orden_codigo UNIQUE (codigo),
    CONSTRAINT fk_katu_orden_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    INDEX idx_katu_orden_usuario (usuario_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_orden_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    orden_id BIGINT NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    medida VARCHAR(20) NOT NULL DEFAULT 'UNIDAD',
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    importe DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_katu_ordenitem_orden FOREIGN KEY (orden_id) REFERENCES katu_orden (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_pago (
    id BIGINT NOT NULL AUTO_INCREMENT,
    orden_id BIGINT NOT NULL,
    metodo VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'APROBADO',
    referencia VARCHAR(60) NOT NULL,
    pagado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_katu_pago_orden FOREIGN KEY (orden_id) REFERENCES katu_orden (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_serie (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tipo VARCHAR(10) NOT NULL,
    serie VARCHAR(10) NOT NULL,
    ultimo_numero INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_katu_serie UNIQUE (tipo, serie)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO katu_serie (tipo, serie, ultimo_numero) VALUES
    ('BOLETA', 'B061', 0),
    ('FACTURA', 'F061', 0);
