-- Ciclo de vida del pago: vigencia posterior, uso, reembolso y unicidad por solicitud

ALTER TABLE katu_orden
    ADD COLUMN vigente_hasta DATETIME(6) NULL AFTER pagado_en,
    ADD COLUMN usado_en DATETIME(6) NULL AFTER vigente_hasta,
    ADD COLUMN reembolsado_en DATETIME(6) NULL AFTER usado_en,
    ADD COLUMN reembolsado_por BIGINT NULL AFTER reembolsado_en,
    ADD COLUMN nota_reembolso VARCHAR(300) NULL AFTER reembolsado_por,
    ADD CONSTRAINT fk_katu_orden_reembolsador FOREIGN KEY (reembolsado_por) REFERENCES usuario (id);

ALTER TABLE kipu_solicitud
    ADD CONSTRAINT uq_kipu_solicitud_orden UNIQUE (orden_id);

UPDATE katu_orden o
JOIN kipu_solicitud s ON s.orden_id = o.id
SET o.vigente_hasta = DATE_ADD(o.pagado_en, INTERVAL 30 DAY)
WHERE o.estado = 'PAGADA'
  AND o.pagado_en IS NOT NULL
  AND o.vigente_hasta IS NULL;

UPDATE katu_orden o
JOIN kipu_solicitud s ON s.orden_id = o.id
SET o.estado = 'USADA',
    o.usado_en = s.actualizado_en
WHERE s.estado = 'APROBADO'
  AND s.pago_estado = 'PAGADO'
  AND o.estado = 'PAGADA';

UPDATE kipu_solicitud
SET pago_estado = 'USADO'
WHERE estado = 'APROBADO'
  AND pago_estado = 'PAGADO';

UPDATE kipu_solicitud s
JOIN katu_orden o ON o.id = s.orden_id
SET s.pago_estado = 'REEMBOLSO_PENDIENTE',
    o.estado = 'REEMBOLSO_PENDIENTE'
WHERE s.estado = 'RECHAZADO'
  AND s.pago_estado = 'PAGADO';
