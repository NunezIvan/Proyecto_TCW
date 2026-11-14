-- Integración de pago Katu ↔ Kipu

ALTER TABLE katu_orden
    ADD COLUMN referencia_tipo VARCHAR(30) NULL AFTER razon_social,
    ADD COLUMN referencia_id BIGINT NULL AFTER referencia_tipo,
    ADD INDEX idx_katu_orden_referencia (referencia_tipo, referencia_id);

ALTER TABLE kipu_solicitud
    ADD COLUMN orden_id BIGINT NULL AFTER correo,
    ADD COLUMN pago_estado VARCHAR(20) NOT NULL DEFAULT 'NO_REQUIERE' AFTER orden_id,
    ADD CONSTRAINT fk_kipu_solicitud_orden FOREIGN KEY (orden_id) REFERENCES katu_orden (id),
    ADD INDEX idx_kipu_solicitud_orden (orden_id);

UPDATE kipu_solicitud s
JOIN kipu_tramite t ON t.id = s.tramite_id
SET s.pago_estado = CASE
        WHEN s.estado IN ('APROBADO', 'RECHAZADO') THEN 'PAGADO'
        ELSE 'PENDIENTE'
    END
WHERE t.katu_servicio_id IS NOT NULL;
