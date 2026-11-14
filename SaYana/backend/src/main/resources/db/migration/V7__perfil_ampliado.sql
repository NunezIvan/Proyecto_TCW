-- Catálogos: se retira el catálogo de parámetros
DROP TABLE IF EXISTS parametro;

-- Perfil ampliado (persona)
ALTER TABLE persona
    ADD COLUMN apellido_paterno VARCHAR(120) NULL,
    ADD COLUMN apellido_materno VARCHAR(120) NULL,
    ADD COLUMN correo_personal VARCHAR(150) NULL,
    ADD COLUMN celular VARCHAR(20) NULL,
    ADD COLUMN telefono_fijo VARCHAR(20) NULL,
    ADD COLUMN sexo VARCHAR(1) NULL,
    ADD COLUMN estado_civil VARCHAR(20) NULL,
    ADD COLUMN fecha_nacimiento DATE NULL,
    ADD COLUMN direccion VARCHAR(200) NULL,
    ADD COLUMN distrito VARCHAR(100) NULL,
    ADD COLUMN provincia VARCHAR(100) NULL,
    ADD COLUMN departamento VARCHAR(100) NULL,
    ADD COLUMN referencia VARCHAR(200) NULL;

-- Sesiones: información de dispositivo y actividad
ALTER TABLE sesion
    ADD COLUMN user_agent VARCHAR(300) NULL,
    ADD COLUMN ip VARCHAR(45) NULL,
    ADD COLUMN ultimo_uso DATETIME(6) NULL;

-- Datos de ejemplo para las cuentas de demostración
UPDATE persona SET apellido_paterno = 'SaYana', apellido_materno = 'Demo',
    correo_personal = 'admin@unmsm.edu.pe', celular = '900000001', telefono_fijo = NULL,
    sexo = 'M', estado_civil = 'Soltero', fecha_nacimiento = '1990-01-15',
    direccion = 'Ciudad Universitaria', distrito = 'Lima', provincia = 'Lima', departamento = 'Lima',
    referencia = 'Pabellón de Ingeniería'
WHERE id = 1;

UPDATE persona SET apellido_paterno = 'SaYana', apellido_materno = 'Demo',
    correo_personal = 'supervisor@unmsm.edu.pe', celular = '900000002', telefono_fijo = '01 6197000',
    sexo = 'F', estado_civil = 'Casado', fecha_nacimiento = '1985-06-20',
    direccion = 'Av. Venezuela s/n', distrito = 'Lima', provincia = 'Lima', departamento = 'Lima',
    referencia = 'Oficina de Supervisión'
WHERE id = 2;

UPDATE persona SET apellido_paterno = 'SaYana', apellido_materno = 'Demo',
    correo_personal = 'tecnico@unmsm.edu.pe', celular = '900000003', telefono_fijo = NULL,
    sexo = 'M', estado_civil = 'Soltero', fecha_nacimiento = '1995-03-10',
    direccion = 'Ciudad Universitaria', distrito = 'Lima', provincia = 'Lima', departamento = 'Lima',
    referencia = 'Taller de mantenimiento'
WHERE id = 3;

UPDATE persona SET apellido_paterno = 'Demo', apellido_materno = 'Alumno',
    correo_personal = 'alumno.demo@correo.com', celular = '900000004', telefono_fijo = NULL,
    sexo = 'F', estado_civil = 'Soltero', fecha_nacimiento = '2003-11-05',
    direccion = 'Av. Universitaria 1801', distrito = 'San Miguel', provincia = 'Lima', departamento = 'Lima',
    referencia = 'Frente al campus'
WHERE id = 4;

-- Cuenta institucional del integrante (si ya existe en la base)
UPDATE persona SET nombres = 'IVAN JOAQUIN', apellido_paterno = 'NUÑEZ', apellido_materno = 'CARDENAS',
    correo_personal = 'ivan.nunezc@unmsm.edu.pe', celular = '982974756', telefono_fijo = NULL,
    sexo = 'M', estado_civil = 'Soltero', fecha_nacimiento = '2005-08-25',
    direccion = 'Ciudad Universitaria', distrito = 'Lima', provincia = 'Lima', departamento = 'Lima',
    referencia = 'Facultad de Ingeniería de Sistemas e Informática'
WHERE id = (SELECT persona_id FROM usuario WHERE correo = 'ivan.nunezc@unmsm.edu.pe');
