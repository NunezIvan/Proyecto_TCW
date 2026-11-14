-- Roles con ámbito de facultad: un usuario ejerce un rol en una facultad
-- concreta (puede ser distinta de su facultad de adscripción).
CREATE TABLE usuario_facultad_rol (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    rol_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_usuario_facultad_rol UNIQUE (usuario_id, facultad_codigo, rol_id),
    CONSTRAINT fk_ufr_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_ufr_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    CONSTRAINT fk_ufr_rol FOREIGN KEY (rol_id) REFERENCES rol (id),
    INDEX idx_ufr_facultad_rol (facultad_codigo, rol_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- El técnico queda adscrito a una facultad distinta de la que opera (F0601 -> F0620)
UPDATE usuario
SET facultad = 'FACULTAD DE CIENCIAS ADMINISTRATIVAS', unidep_codigo = 'F0601'
WHERE id = 3;

-- Los roles de gestión/atención pasan de globales a ámbitos por facultad
DELETE FROM usuario_rol WHERE usuario_id IN (2, 3, 4);

-- Usuario demo de administrador acotado (ADMIN solo en F0620)
INSERT INTO persona (tipo, tipo_documento_id, numero_documento, nombres, apellidos, correo, activo)
VALUES ('NATURAL', (SELECT id FROM tipo_documento WHERE codigo = 'DNI'), '70000006',
        'Admin', 'FISI', 'admin.fisi@unmsm.edu.pe', TRUE);

INSERT INTO usuario (persona_id, correo, password_hash, perfil_institucional,
                     facultad, unidep_codigo, organizacion_id, activo)
VALUES ((SELECT id FROM persona WHERE correo = 'admin.fisi@unmsm.edu.pe'),
        'admin.fisi@unmsm.edu.pe',
        '$2a$10$qyZEdURv4LCxsPWpQZBzoOc/yB4OEnqaItQOATUGEYWLf4lLhLu1W',
        'ADMINISTRATIVO', 'FACULTAD DE CIENCIAS ADMINISTRATIVAS', 'F0601', NULL, TRUE);

-- Integridad: una facultad en uso no puede eliminarse
ALTER TABLE usuario
    ADD CONSTRAINT fk_usuario_facultad FOREIGN KEY (unidep_codigo) REFERENCES facultad (codigo);
ALTER TABLE katu_precio
    ADD CONSTRAINT fk_katu_precio_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo);

INSERT INTO usuario_facultad_rol (usuario_id, facultad_codigo, rol_id) VALUES
    (2, 'F0620', 3), -- supervisor: SUPERVISOR en FISI
    (2, 'F0601', 3), -- supervisor: SUPERVISOR en Administrativas
    (3, 'F0620', 2), -- técnico: TECNICO en FISI (distinta de su adscripción F0601)
    (3, 'F0607', 3), -- técnico: SUPERVISOR en Químicas (vista superior al cambiar)
    (4, 'F0620', 1), -- alumno: SOLICITANTE en FISI (vista fija)
    ((SELECT id FROM usuario WHERE correo = 'admin.fisi@unmsm.edu.pe'), 'F0620', 4); -- admin acotado
