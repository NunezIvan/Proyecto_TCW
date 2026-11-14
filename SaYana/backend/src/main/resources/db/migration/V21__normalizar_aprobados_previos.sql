-- Normaliza solicitudes aprobadas antes de la revisión documental por requisito

UPDATE kipu_solicitud_requisito r
JOIN kipu_solicitud s ON s.id = r.solicitud_id
SET r.estado = 'VISTO',
    r.revisado_por = 3,
    r.revisado_en = s.actualizado_en
WHERE s.estado = 'APROBADO'
  AND r.estado = 'PENDIENTE';
