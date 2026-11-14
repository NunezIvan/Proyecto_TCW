# cierre-fase3 Specification (delta)

## ADDED Requirements

### Requirement: Requisitos condicionales

Cada requisito DEBE poder limitarse a un perfil institucional y omitirse cuando el solicitante no coincide.

#### Scenario: Requisito para estudiantes
- **DADO** un requisito con condición ESTUDIANTE
- **CUANDO** un usuario administrativo crea la solicitud
- **ENTONCES** el requisito no se agrega a la solicitud

#### Scenario: Configuración
- **DADO** el mantenimiento de requisitos
- **CUANDO** el administrador edita un requisito
- **ENTONCES** puede elegir “Todos” o un perfil institucional

### Requirement: Correo y hardening

El sistema DEBE enviar correos reales por SMTP cuando esté habilitado y validar la firma real de los archivos adjuntos.

#### Scenario: Envío SMTP
- **DADO** el correo habilitado y un servidor SMTP configurado
- **CUANDO** se registra una notificación
- **ENTONCES** se envía el correo y el outbox queda marcado como enviado

#### Scenario: Archivo falso
- **DADO** un archivo con MIME PDF pero contenido que no empieza con `%PDF-`
- **CUANDO** se adjunta a un requisito
- **ENTONCES** la subida se rechaza
