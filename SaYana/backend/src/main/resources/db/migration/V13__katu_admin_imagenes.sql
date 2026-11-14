ALTER TABLE katu_pack
    ADD COLUMN imagen VARCHAR(200) NULL AFTER descripcion;

ALTER TABLE katu_orden_item
    ADD COLUMN servicio_id BIGINT NULL AFTER orden_id,
    ADD CONSTRAINT fk_katu_ordenitem_servicio FOREIGN KEY (servicio_id) REFERENCES katu_servicio (id),
    ADD INDEX idx_katu_ordenitem_servicio (servicio_id);
