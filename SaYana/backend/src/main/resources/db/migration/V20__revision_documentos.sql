-- Revisión documental por requisito: visto/observado, revisor y fecha

ALTER TABLE kipu_solicitud_requisito
    ADD COLUMN admite_archivo BOOLEAN NOT NULL DEFAULT TRUE AFTER nombre,
    ADD COLUMN revisado_por BIGINT NULL AFTER archivo_nombre,
    ADD COLUMN revisado_en DATETIME(6) NULL AFTER revisado_por,
    ADD CONSTRAINT fk_kipu_sol_requisito_revisor FOREIGN KEY (revisado_por) REFERENCES usuario (id),
    ADD INDEX idx_kipu_sol_requisito_estado (solicitud_id, estado);

UPDATE kipu_solicitud_requisito r
JOIN kipu_tramite_requisito t ON t.id = r.requisito_id
SET r.admite_archivo = t.admite_archivo
WHERE r.requisito_id IS NOT NULL;

UPDATE kipu_solicitud_requisito SET estado = 'VISTO' WHERE estado = 'APROBADO';

UPDATE kipu_solicitud_requisito r
JOIN kipu_solicitud s ON s.id = r.solicitud_id
SET r.revisado_por = 3,
    r.revisado_en = s.actualizado_en
WHERE r.estado IN ('VISTO', 'OBSERVADO')
  AND r.revisado_por IS NULL;
