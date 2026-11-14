-- Requisitos condicionados por perfil institucional

ALTER TABLE kipu_tramite_requisito
    ADD COLUMN condicion_perfil VARCHAR(30) NULL AFTER admite_archivo;

ALTER TABLE kipu_solicitud_requisito
    ADD COLUMN condicion_perfil VARCHAR(30) NULL AFTER dependencia_id;

UPDATE kipu_tramite_requisito
SET condicion_perfil = 'ESTUDIANTE'
WHERE nombre = 'Reporte de matrícula';
