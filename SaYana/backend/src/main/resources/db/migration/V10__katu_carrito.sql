CREATE TABLE katu_carrito (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_katu_carrito_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_katu_carrito_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_carrito_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    carrito_id BIGINT NOT NULL,
    servicio_id BIGINT NULL,
    pack_id BIGINT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    agregado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_katu_carritoitem_carrito FOREIGN KEY (carrito_id) REFERENCES katu_carrito (id),
    CONSTRAINT fk_katu_carritoitem_servicio FOREIGN KEY (servicio_id) REFERENCES katu_servicio (id),
    CONSTRAINT fk_katu_carritoitem_pack FOREIGN KEY (pack_id) REFERENCES katu_pack (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
