ALTER TABLE comprobante
    ADD COLUMN orden_id BIGINT NULL AFTER usuario_id,
    ADD COLUMN cliente_nombre VARCHAR(200) NULL AFTER concepto,
    ADD COLUMN doc_tipo VARCHAR(10) NULL AFTER cliente_nombre,
    ADD COLUMN doc_numero VARCHAR(20) NULL AFTER doc_tipo,
    ADD COLUMN razon_social VARCHAR(200) NULL AFTER doc_numero,
    ADD COLUMN observacion VARCHAR(200) NULL AFTER razon_social,
    ADD COLUMN subtotal DECIMAL(10, 2) NULL AFTER observacion,
    ADD COLUMN igv DECIMAL(10, 2) NULL AFTER subtotal,
    ADD COLUMN total DECIMAL(10, 2) NULL AFTER igv,
    ADD COLUMN unidad VARCHAR(200) NULL AFTER total;

CREATE TABLE comprobante_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    comprobante_id BIGINT NOT NULL,
    medida VARCHAR(20) NOT NULL DEFAULT 'UNIDAD',
    cantidad INT NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    importe DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_comprobanteitem_comprobante FOREIGN KEY (comprobante_id) REFERENCES comprobante (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

UPDATE comprobante c
JOIN usuario u ON u.id = c.usuario_id
JOIN persona p ON p.id = u.persona_id
SET c.cliente_nombre = COALESCE(p.razon_social, CONCAT_WS(' ', p.nombres, p.apellido_paterno, p.apellido_materno)),
    c.doc_tipo = (SELECT td.codigo FROM tipo_documento td WHERE td.id = p.tipo_documento_id),
    c.doc_numero = p.numero_documento,
    c.razon_social = p.razon_social,
    c.subtotal = c.monto,
    c.igv = 0.00,
    c.total = c.monto,
    c.unidad = 'FACULTAD DE ING. DE SISTEMAS E INFORMATICA';

INSERT INTO comprobante_item (comprobante_id, medida, cantidad, descripcion, precio_unitario, importe)
SELECT id, 'UNIDAD', 1, concepto, monto, monto FROM comprobante;
