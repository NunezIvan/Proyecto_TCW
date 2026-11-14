-- Kipu: plantillas de documentos por trámite y solicitudes de ejemplo con estados variados

INSERT INTO kipu_tramite_plantilla (tramite_id, nombre, descripcion, archivo, archivo_nombre, orden) VALUES
    (1, 'Formato de solicitud', 'Formato para solicitar el historial académico; completa, firma y adjúntalo.', 'plantillas/1/formato-solicitud.pdf', 'Formato de solicitud - Historial académico.pdf', 1),
    (2, 'Formato de solicitud', 'Formato para solicitar la constancia de matrícula; completa, firma y adjúntalo.', 'plantillas/2/formato-solicitud.pdf', 'Formato de solicitud - Constancia de matrícula.pdf', 1),
    (4, 'Formato de solicitud', 'Formato para solicitar la carpeta de título profesional; completa, firma y adjúntalo.', 'plantillas/4/formato-solicitud.pdf', 'Formato de solicitud - Carpeta de título profesional.pdf', 1),
    (5, 'Formato de solicitud', 'Formato para solicitar la reserva de matrícula; completa, firma y adjúntalo.', 'plantillas/5/formato-solicitud.pdf', 'Formato de solicitud - Reserva de matrícula.pdf', 1),
    (9, 'Formato de solicitud', 'Formato para presentar una solicitud simple; completa, firma y adjúntalo.', 'plantillas/9/formato-solicitud.pdf', 'Formato de solicitud - Solicitud simple.pdf', 1),
    (10, 'Formato de solicitud', 'Formato para solicitar información pública; completa, firma y adjúntalo.', 'plantillas/10/formato-solicitud.pdf', 'Formato de solicitud - Solicitud de información.pdf', 1),
    (15, 'Formato de solicitud', 'Formato para solicitar la rectificación de matrícula; completa, firma y adjúntalo.', 'plantillas/15/formato-solicitud.pdf', 'Formato de solicitud - Rectificación de matrícula.pdf', 1),
    (16, 'Formato de solicitud', 'Formato para solicitar la ampliación de matrícula; completa, firma y adjúntalo.', 'plantillas/16/formato-solicitud.pdf', 'Formato de solicitud - Ampliación de matrícula.pdf', 1),
    (17, 'Formato de solicitud', 'Formato para solicitar el retiro de matrícula; completa, firma y adjúntalo.', 'plantillas/17/formato-solicitud.pdf', 'Formato de solicitud - Retiro de matrícula.pdf', 1),
    (18, 'Formato de solicitud', 'Formato para justificar inasistencias; completa, firma y adjúntalo.', 'plantillas/18/formato-solicitud.pdf', 'Formato de solicitud - Justificación de inasistencias.pdf', 1);

INSERT INTO kipu_solicitud (id, codigo, usuario_id, tramite_id, facultad_codigo, asunto, estado, observacion, celular, correo, creado_en, actualizado_en) VALUES
    (1001, 'UNMSM-202600101', 4, 2, 'F0620', 'Constancia de matrícula del semestre 2026-II', 'APROBADO', NULL, '987654321', 'alumno@unmsm.edu.pe', '2026-09-12 09:15:00', '2026-09-15 11:40:00'),
    (1002, 'UNMSM-202600102', 4, 9, 'F0620', 'Solicitud simple para cambio de sección', 'OBSERVADO', 'Adjunta el documento de sustento legible y firmado.', '987654321', 'alumno@unmsm.edu.pe', '2026-09-20 10:05:00', '2026-09-22 15:20:00'),
    (1003, 'UNMSM-202600103', 4, 15, 'F0620', 'Rectificación de matrícula en curso de especialidad', 'CORREGIDO', NULL, '987654321', 'alumno@unmsm.edu.pe', '2026-10-01 08:40:00', '2026-10-05 12:10:00'),
    (1004, 'UNMSM-202600104', 4, 1, 'F0620', 'Historial académico para postulación externa', 'RECHAZADO', 'La solicitud no corresponde a la facultad; regulariza tu matrícula primero.', '987654321', 'alumno@unmsm.edu.pe', '2026-10-10 16:25:00', '2026-10-12 09:30:00'),
    (1005, 'UNMSM-202600105', 4, 3, 'F0620', 'Constancia de estudios para trámite bancario', 'REGISTRADO', NULL, '987654321', 'alumno@unmsm.edu.pe', '2026-11-05 11:45:00', '2026-11-05 11:45:00'),
    (1006, 'UNMSM-202600106', 4, 10, 'F0620', 'Solicitud de información sobre cronograma de trámites', 'REGISTRADO', NULL, '987654321', 'alumno@unmsm.edu.pe', '2026-11-06 14:20:00', '2026-11-06 14:20:00'),
    (1007, 'UNMSM-202600107', 2, 5, 'F0620', 'Reserva de matrícula por comisión de servicio', 'APROBADO', NULL, '976543210', 'supervisor@unmsm.edu.pe', '2026-10-15 09:10:00', '2026-10-17 10:05:00'),
    (1008, 'UNMSM-202600108', 2, 18, 'F0620', 'Justificación de inasistencias por comisión académica', 'OBSERVADO', 'Adjunta la justificación firmada por el coordinador.', '976543210', 'supervisor@unmsm.edu.pe', '2026-11-04 08:55:00', '2026-11-05 16:30:00');

INSERT INTO kipu_solicitud_requisito (solicitud_id, requisito_id, nombre, estado, observacion, archivo, archivo_nombre, orden) VALUES
    (1001, 3, 'Solicitud', 'APROBADO', NULL, 'solicitudes/demo-1001/1.pdf', 'Solicitud.pdf', 1),
    (1001, 4, 'Reporte de matrícula', 'APROBADO', NULL, 'solicitudes/demo-1001/2.pdf', 'Reporte de matrícula.pdf', 2),
    (1002, 19, 'Solicitud', 'APROBADO', NULL, 'solicitudes/demo-1002/1.pdf', 'Solicitud.pdf', 1),
    (1002, 20, 'Documento de sustento', 'OBSERVADO', 'El documento está incompleto.', NULL, NULL, 2),
    (1003, 31, 'Solicitud', 'APROBADO', NULL, 'solicitudes/demo-1003/1.pdf', 'Solicitud.pdf', 1),
    (1003, 32, 'Documento de sustento', 'APROBADO', NULL, 'solicitudes/demo-1003/2.pdf', 'Documento de sustento.pdf', 2),
    (1004, 1, 'Solicitud', 'PENDIENTE', NULL, NULL, NULL, 1),
    (1004, 2, 'Documento de identidad', 'PENDIENTE', NULL, NULL, NULL, 2),
    (1005, 5, 'Solicitud', 'PENDIENTE', NULL, NULL, NULL, 1),
    (1005, 6, 'Historial académico', 'PENDIENTE', NULL, NULL, NULL, 2),
    (1006, 21, 'Solicitud', 'PENDIENTE', NULL, NULL, NULL, 1),
    (1006, 22, 'Documento de sustento', 'PENDIENTE', NULL, NULL, NULL, 2),
    (1007, 10, 'Solicitud', 'APROBADO', NULL, 'solicitudes/demo-1007/1.pdf', 'Solicitud.pdf', 1),
    (1007, 11, 'Documento de identidad', 'APROBADO', NULL, 'solicitudes/demo-1007/2.pdf', 'Documento de identidad.pdf', 2),
    (1008, 37, 'Solicitud', 'APROBADO', NULL, 'solicitudes/demo-1008/1.pdf', 'Solicitud.pdf', 1),
    (1008, 38, 'Documento de sustento', 'OBSERVADO', 'Falta la firma del coordinador.', NULL, NULL, 2);

INSERT INTO kipu_solicitud_evento (solicitud_id, estado, descripcion, actor_id, creado_en) VALUES
    (1001, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-09-12 09:15:00'),
    (1001, 'APROBADO', 'Solicitud aprobada por la facultad.', 3, '2026-09-15 11:40:00'),
    (1002, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-09-20 10:05:00'),
    (1002, 'OBSERVADO', 'Solicitud observada: Adjunta el documento de sustento legible y firmado.', 3, '2026-09-22 15:20:00'),
    (1003, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-10-01 08:40:00'),
    (1003, 'OBSERVADO', 'Solicitud observada: El documento de sustento no es legible.', 3, '2026-10-03 10:15:00'),
    (1003, 'CORREGIDO', 'Solicitud corregida por el solicitante.', 4, '2026-10-05 12:10:00'),
    (1004, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-10-10 16:25:00'),
    (1004, 'RECHAZADO', 'Solicitud rechazada: La solicitud no corresponde a la facultad; regulariza tu matrícula primero.', 3, '2026-10-12 09:30:00'),
    (1005, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-11-05 11:45:00'),
    (1006, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-11-06 14:20:00'),
    (1007, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-10-15 09:10:00'),
    (1007, 'APROBADO', 'Solicitud aprobada por la facultad.', 3, '2026-10-17 10:05:00'),
    (1008, 'REGISTRADO', 'Solicitud registrada en la mesa de partes.', NULL, '2026-11-04 08:55:00'),
    (1008, 'OBSERVADO', 'Solicitud observada: Adjunta la justificación firmada por el coordinador.', 3, '2026-11-05 16:30:00');
