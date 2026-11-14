# Spec Delta: Identidad del hub SaYana

## Purpose

Identidad única del ecosistema con acceso dual (SSO interno y registro externo con DNI/RUC), roles por módulo y gestión de sesión.

## ADDED Requirements

### Requirement: Registro externo de persona natural

El sistema DEBE permitir el registro de personas naturales con DNI, nombres, correo y contraseña, validando el DNI con el adaptador RENIEC simulado (formato y existencia); un DNI inválido DEBE rechazarse sin crear la cuenta. Historia: como persona externa, quiero registrarme con mi DNI para usar los servicios.

#### Scenario: Registro correcto de persona natural
- **DADO** que la persona completa DNI válido, nombres, correo y contraseña segura
- **CUANDO** envía el formulario de registro
- **ENTONCES** el sistema crea la cuenta de persona natural
- **Y** permite iniciar sesión con esas credenciales

#### Scenario: DNI inválido
- **DADO** que la persona ingresa un DNI con formato inválido o inexistente
- **CUANDO** envía el formulario de registro
- **ENTONCES** el sistema rechaza el registro con un mensaje de validación
- **Y** no crea la cuenta

### Requirement: Registro externo de persona jurídica

El sistema DEBE permitir el registro de personas jurídicas con RUC, razón social, representante, correo y contraseña, validando el RUC con el adaptador SUNAT simulado; un RUC inválido DEBE rechazarse. Historia: como empresa, quiero registrarme con mi RUC para gestionar servicios institucionales.

#### Scenario: Registro correcto de persona jurídica
- **DADO** que la empresa completa RUC válido, razón social, representante y credenciales
- **CUANDO** envía el formulario de registro
- **ENTONCES** el sistema crea la cuenta de persona jurídica
- **Y** la asocia a su organización

#### Scenario: RUC inválido
- **DADO** que la empresa ingresa un RUC inválido o inactivo
- **CUANDO** envía el formulario
- **ENTONCES** el sistema rechaza el registro con un mensaje de validación

### Requirement: SSO interno simulado

El sistema DEBE autenticar cuentas con correo institucional `@unmsm.edu.pe` mediante el adaptador SSO simulado y asignar el perfil correspondiente; un correo de otro dominio DEBE rechazarse en esta vía. Historia: como miembro de la comunidad, quiero ingresar con mi correo institucional.

#### Scenario: SSO correcto
- **DADO** que el usuario accede con un correo `@unmsm.edu.pe` válido
- **CUANDO** completa el flujo SSO simulado
- **ENTONCES** el sistema emite la sesión
- **Y** le asigna el perfil institucional correspondiente

#### Scenario: Correo no institucional
- **DADO** que el usuario intenta el SSO con un correo de otro dominio
- **CUANDO** lo envía
- **ENTONCES** el sistema lo rechaza en esa vía
- **Y** sugiere la ruta de registro externo

### Requirement: Inicio de sesión externo

El sistema DEBE autenticar a los usuarios externos con correo y contraseña y emitir un token JWT con vigencia limitada; credenciales inválidas DEBEN responder con un mensaje genérico. 

#### Scenario: Inicio de sesión correcto
- **DADO** que existe una cuenta externa activa
- **CUANDO** el usuario ingresa sus credenciales correctas
- **ENTONCES** el sistema emite el token JWT
- **Y** lo redirige al hub

#### Scenario: Credenciales inválidas
- **DADO** que el usuario ingresa credenciales incorrectas
- **CUANDO** intenta iniciar sesión
- **ENTONCES** el sistema rechaza el acceso con un mensaje genérico
- **Y** no emite token

### Requirement: Roles y permisos por módulo

Cada aplicación y endpoint del ecosistema DEBE restringir el acceso según el rol del usuario (solicitante, técnico, supervisor, administrador); una operación sin permiso DEBE responder con error de autorización. Historia: como administrador, quiero controlar qué módulos ve cada rol.

#### Scenario: Acceso permitido por rol
- **DADO** que un supervisor autenticado accede al dashboard del hub
- **CUANDO** realiza una operación permitida para su rol
- **ENTONCES** el sistema la ejecuta

#### Scenario: Acceso denegado por rol
- **DADO** que un solicitante intenta una operación exclusiva de administrador
- **CUANDO** envía la petición
- **ENTONCES** el sistema responde con error de autorización
- **Y** no ejecuta cambios

### Requirement: Sesión y cierre

El sistema DEBE exigir reautenticación cuando el token expire y DEBE cerrar la sesión del usuario al solicitarlo, descartando el token local. 

#### Scenario: Token expirado
- **DADO** que el token del usuario expiró
- **CUANDO** intenta acceder a un módulo protegido
- **ENTONCES** el sistema exige volver a iniciar sesión

#### Scenario: Cierre de sesión
- **DADO** que el usuario autenticado cierra sesión
- **CUANDO** confirma la acción
- **ENTONCES** el sistema descarta la sesión local
- **Y** lo redirige a la landing pública
