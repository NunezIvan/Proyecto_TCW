-- Catálogos base y usuarios de demostración (contraseña documentada en el README)

INSERT INTO tipo_documento (id, codigo, nombre, activo) VALUES
    (1, 'DNI', 'Documento Nacional de Identidad', TRUE),
    (2, 'RUC', 'Registro Único de Contribuyentes', TRUE),
    (3, 'CE', 'Carné de Extranjería', TRUE),
    (4, 'PAS', 'Pasaporte', TRUE);

INSERT INTO rol (id, codigo, nombre, descripcion, activo) VALUES
    (1, 'SOLICITANTE', 'Solicitante', 'Usa los servicios del ecosistema', TRUE),
    (2, 'TECNICO', 'Técnico de mantenimiento', 'Atiende incidencias y tareas operativas', TRUE),
    (3, 'SUPERVISOR', 'Supervisor', 'Supervisa la atención y consulta indicadores', TRUE),
    (4, 'ADMINISTRADOR', 'Administrador', 'Gestiona usuarios, roles y catálogos', TRUE);

INSERT INTO persona (id, tipo, tipo_documento_id, numero_documento, nombres, apellidos, correo, activo) VALUES
    (1, 'NATURAL', 1, '70000001', 'Administrador', 'SaYana', 'admin@unmsm.edu.pe', TRUE),
    (2, 'NATURAL', 1, '70000002', 'Supervisor', 'SaYana', 'supervisor@unmsm.edu.pe', TRUE),
    (3, 'NATURAL', 1, '70000003', 'Técnico', 'SaYana', 'tecnico@unmsm.edu.pe', TRUE),
    (4, 'NATURAL', 1, '70000004', 'Alumno', 'Demo', 'alumno@unmsm.edu.pe', TRUE);

INSERT INTO persona (id, tipo, tipo_documento_id, numero_documento, razon_social, representante_legal, correo, activo) VALUES
    (5, 'JURIDICA', 2, '20123456786', 'Proveedor Demo SAC', 'Representante Demo', 'empresa@proveedor.demo', TRUE);

INSERT INTO organizacion (id, persona_juridica_id, nombre, tipo, activo) VALUES
    (1, 5, 'Proveedor Demo SAC', 'EMPRESA', TRUE);

INSERT INTO usuario (id, persona_id, correo, password_hash, perfil_institucional, organizacion_id, activo) VALUES
    (1, 1, 'admin@unmsm.edu.pe', '$2a$10$qyZEdURv4LCxsPWpQZBzoOc/yB4OEnqaItQOATUGEYWLf4lLhLu1W', 'ADMINISTRATIVO', NULL, TRUE),
    (2, 2, 'supervisor@unmsm.edu.pe', '$2a$10$qyZEdURv4LCxsPWpQZBzoOc/yB4OEnqaItQOATUGEYWLf4lLhLu1W', 'ADMINISTRATIVO', NULL, TRUE),
    (3, 3, 'tecnico@unmsm.edu.pe', '$2a$10$qyZEdURv4LCxsPWpQZBzoOc/yB4OEnqaItQOATUGEYWLf4lLhLu1W', 'ADMINISTRATIVO', NULL, TRUE),
    (4, 4, 'alumno@unmsm.edu.pe', '$2a$10$qyZEdURv4LCxsPWpQZBzoOc/yB4OEnqaItQOATUGEYWLf4lLhLu1W', 'ESTUDIANTE', NULL, TRUE),
    (5, 5, 'empresa@proveedor.demo', '$2a$10$qyZEdURv4LCxsPWpQZBzoOc/yB4OEnqaItQOATUGEYWLf4lLhLu1W', NULL, 1, TRUE);

INSERT INTO usuario_rol (usuario_id, rol_id) VALUES
    (1, 4),
    (2, 3),
    (3, 2),
    (4, 1),
    (5, 1);
