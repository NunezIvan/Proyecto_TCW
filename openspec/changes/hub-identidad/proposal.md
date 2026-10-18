# Proposal: Hub e identidad SaYana (Fase II - MVP)

## Why

Hoy la comunidad sanmarquina y el público externo interactúan con la universidad mediante plataformas fragmentadas (pagar en San Market, subir comprobantes al MAT, trámites presenciales o portales dispersos). El ecosistema SaYana necesita un **punto de entrada único** que unifique la identidad, la navegación y los servicios transversales antes de construir los módulos de negocio (Katu, Kipu, Kancha).

Este change es el **primer entregable de la Fase II (MVP)** y cubre el módulo mínimo del curso de autenticación, más la landing pública, el app switcher, las notificaciones, la wallet y la administración base. Aporta directamente al MVP full-stack end-to-end de la Fase II.

**Actores:** comunidad interna UNMSM (estudiante, docente, investigador, personal administrativo) con SSO `@unmsm.edu.pe`; público externo (persona natural con DNI, persona jurídica con RUC); y roles operativos del ecosistema (solicitante, técnico, supervisor, administrador).

**Historias de usuario representativas (épica G4TCW-183):**

- Como visitante, quiero una página de inicio con la identidad SaYana para entender el ecosistema y elegir cómo ingresar.
- Como miembro de la comunidad UNMSM, quiero iniciar sesión con mi correo institucional para acceder a los módulos según mi perfil.
- Como persona externa, quiero registrarme con mi DNI o RUC para usar los servicios sin correo institucional.
- Como usuario autenticado, quiero cambiar de aplicación (Hub, Katu, Kipu, Kancha) con una transición clara para saber dónde estoy.
- Como usuario, quiero una bandeja de notificaciones y mi wallet de comprobantes para hacer seguimiento de mis operaciones.
- Como administrador, quiero gestionar usuarios, roles y catálogos para mantener el ecosistema operativo.

## What Changes

- **Landing hero SaYana**: página pública previa al login con ruteo por audiencia (Comunidad UNMSM / Público externo) y presentación de los módulos Katu, Kipu y Kancha.
- **Identidad dual**: registro y login externo con DNI/RUC (validación RENIEC/SUNAT simulada vía adaptador) y SSO interno simulado para `@unmsm.edu.pe`, con JWT, roles y permisos por módulo.
- **App switcher**: conmutador de aplicaciones del ecosistema con transiciones animadas entre módulos.
- **Servicios del hub**: bandeja central de notificaciones y wallet inicial de comprobantes.
- **Administración y dashboard**: gestión de usuarios, roles y catálogos transversales; indicadores de uso y atención del hub.
- **Fuera de alcance de este change**: la funcionalidad de Katu (pagos), Kipu (trámites) y Kancha (espacios/incidencias) — tienen changes propios; las integraciones reales (RENIEC, SUNAT, pasarela, SSO productivo) — se implementan como adaptadores simulados; OTP por SMS/email real.

## Capabilities

### New Capabilities

- `hub-landing`: página pública con hero, ruteo por audiencia y presentación del ecosistema.
- `hub-identidad`: registro externo (DNI/RUC), SSO interno simulado, login externo, roles/permisos y sesión.
- `hub-navegacion`: app switcher con transiciones y navegación protegida por rol.
- `hub-servicios`: bandeja central de notificaciones y wallet de comprobantes.
- `hub-administracion`: gestión de usuarios, roles y catálogos; dashboard de indicadores del hub.

### Modified Capabilities

- Ninguna: la línea base actual (solicitudes de servicio del MVP previo) permanece intacta; este change introduce capacidades nuevas del ecosistema.

## Impact

- **Frontend**: nuevo proyecto `frontend/` (React + Vite + PrimeReact + Sakai) con la landing, el shell del hub, el app switcher y las vistas de identidad/servicios/administración.
- **Backend**: nuevo módulo `hub-identity` en el monolito modular de Spring Boot, con adaptadores simulados de SSO, RENIEC/SUNAT y notificaciones.
- **Base de datos**: tablas de identidad (persona natural/jurídica, tipo_documento, usuario, rol, organizacion, sesion, auditoria) y transversales (notificacion, archivo).
- **Jira**: épica `Fase II — Hub e identidad SaYana` (G4TCW-183) con 8 tareas.
- **Cronograma**: Fase II (18 oct - 14 nov 2026); habilita el MVP end-to-end del ecosistema.
