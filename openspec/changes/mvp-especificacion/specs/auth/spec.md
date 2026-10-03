# Spec Delta: Autenticación y autorización

## Purpose

Permite que los usuarios se registren e inicien sesión, y garantiza que cada módulo del sistema solo sea accesible según el rol asignado.

## ADDED Requirements

### Requirement: Registro de usuario

El sistema DEBE permitir el registro con nombre, correo y contraseña, asignando el rol Estudiante por defecto; los correos duplicados y las contraseñas débiles DEBEN rechazarse con un mensaje de validación. Historia: como estudiante, quiero registrarme para acceder al sistema.

#### Scenario: Registro correcto
- **DADO** que la persona completa nombre, correo válido y contraseña segura
- **CUANDO** envía el formulario de registro
- **ENTONCES** el sistema crea la cuenta con rol Estudiante
- **Y** permite iniciar sesión con esas credenciales

#### Scenario: Correo ya registrado
- **DADO** que ya existe una cuenta con el correo indicado
- **CUANDO** la persona intenta registrarse con ese correo
- **ENTONCES** el sistema rechaza el registro
- **Y** muestra un mensaje de validación sin crear la cuenta

#### Scenario: Contraseña débil o campos incompletos
- **DADO** que la persona omite un campo obligatorio o usa una contraseña débil
- **CUANDO** envía el formulario de registro
- **ENTONCES** el sistema no crea la cuenta
- **Y** indica los campos o reglas incumplidas

### Requirement: Inicio de sesión

El sistema DEBE autenticar credenciales válidas y emitir un token JWT o sesión con vigencia limitada; ante credenciales inválidas DEBE responder con un mensaje genérico que no revele si el correo existe. Historia: como usuario registrado, quiero iniciar sesión para acceder a mis funciones según mi rol.

#### Scenario: Inicio de sesión correcto
- **DADO** que existe una cuenta activa con credenciales correctas
- **CUANDO** el usuario inicia sesión
- **ENTONCES** el sistema emite el token o sesión
- **Y** redirige al módulo correspondiente a su rol

#### Scenario: Credenciales inválidas
- **DADO** que el usuario ingresa un correo o contraseña incorrectos
- **CUANDO** intenta iniciar sesión
- **ENTONCES** el sistema rechaza el acceso con un mensaje genérico
- **Y** no emite token ni sesión

#### Scenario: Sesión expirada
- **DADO** que el token o la sesión del usuario expiró
- **CUANDO** intenta acceder a un módulo protegido
- **ENTONCES** el sistema exige volver a iniciar sesión

### Requirement: Autorización por roles

Cada endpoint y vista DEBE restringir el acceso según los roles Estudiante, Técnico, Supervisor y Administrador; una operación sin permiso DEBE responder con error de autorización sin ejecutar cambios. Historia: como administrador, quiero controlar permisos por rol para proteger la información.

#### Scenario: Acceso permitido por rol
- **DADO** que un usuario autenticado con rol Supervisor accede a la gestión de solicitudes
- **CUANDO** realiza una operación permitida para su rol
- **ENTONCES** el sistema ejecuta la operación

#### Scenario: Acceso denegado por rol
- **DADO** que un usuario autenticado con rol Estudiante intenta una operación exclusiva de Supervisor
- **CUANDO** envía la petición
- **ENTONCES** el sistema responde con error de autorización
- **Y** no ejecuta ningún cambio

### Requirement: Auditoría de acceso

El sistema DEBE registrar en bitácora cada inicio de sesión exitoso y cada intento fallido, con fecha, usuario o correo y resultado, para permitir la trazabilidad y la identificación de incidentes.

#### Scenario: Bitácora de inicios de sesión
- **DADO** que un usuario inicia sesión correctamente y otro intenta con credenciales inválidas
- **CUANDO** el administrador revisa la bitácora de accesos
- **ENTONCES** el sistema muestra ambos eventos con fecha y resultado
