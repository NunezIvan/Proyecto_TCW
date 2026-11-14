# Proposal: Especificación del MVP de gestión de servicios universitarios (Fase I)

## Why

Hoy las solicitudes de servicio universitarias (mantenimiento, incidencias de infraestructura, soporte informático, trámites administrativos y reservas de ambientes) se gestionan por correos, formularios, llamadas o sistemas aislados. Esto provoca pérdida y duplicación de solicitudes, ausencia de seguimiento y trazabilidad, dificultad para saber quién es responsable, y falta de indicadores para medir la calidad de la atención.

Esta propuesta especifica el MVP completo antes de construir nada: es el producto de la Fase I (Semana 8) y la línea base que la implantación full-stack de la Semana 12 deberá cumplir. Aporta directamente al MVP full-stack (login → registrar solicitud → MySQL → consultar → cambiar estado).

**Actores:** Estudiante (registra consultas y solicitudes), Docente y personal administrativo (solicitantes), Técnico (atiende lo asignado), Supervisor (asigna, prioriza y supervisa), Administrador (gestiona usuarios, catálogos y configuración).

**Historias de usuario representativas:**

- Como estudiante, quiero registrar una solicitud para informar un problema existente en mi facultad.
- Como estudiante, quiero consultar el estado de mis solicitudes para saber cómo avanza mi requerimiento.
- Como técnico, quiero actualizar el estado y comentar las solicitudes asignadas para dejar trazabilidad de la atención.
- Como supervisor, quiero asignar y priorizar solicitudes para distribuir la carga del equipo.
- Como supervisor, quiero visualizar indicadores de atención para tomar decisiones.
- Como administrador, quiero gestionar usuarios, roles y catálogos para mantener la plataforma operativa.

## What Changes

- Se especifican las 5 capabilities del MVP con requisitos verificables y escenarios Gherkin en español (camino feliz, error/validación y autorización por rol): autenticación y roles, registro de solicitudes, gestión con flujo de estados, dashboard de indicadores y administración de catálogos.
- Se fija la arquitectura preliminar (React ↔ API REST ↔ Spring Boot ↔ MySQL), el modelo de datos y el contrato inicial de la API.
- Se documentan wireframes/mockups y la paleta visual del producto.
- Se consolida el documento de Fase I (`ENTREGABLE_FASE1_GRUPO4.docx`) con trazabilidad hacia Jira.
- **Fuera de alcance de este change:** el prototipo navegable HTML/CSS/JS (va en el change `prototipo-navegable`), notificaciones, reserva de ambientes con calendario, recuperación de contraseña, GraphQL/gRPC/webhooks, aplicación móvil, despliegue e infraestructura (Fase III) e implementación full-stack (Fase II).

## Capabilities

### New Capabilities

- `auth`: autenticación (registro, inicio de sesión, JWT o sesión), autorización por roles (Estudiante, Técnico, Supervisor, Administrador) y validación de acceso a los módulos.
- `service-requests`: registro de solicitudes con código único, campos obligatorios (categoría, descripción, ubicación, prioridad, evidencias) y validaciones; consulta del propio historial.
- `request-management`: flujo de estados (Registrada → En evaluación → Asignada → En atención → Resuelta → Cerrada), asignación de responsables, comentarios y evidencias de atención.
- `dashboard`: indicadores de solicitudes registradas, pendientes, atendidas, por categoría, prioridad y responsable; tiempo promedio de atención; porcentaje de resueltas y vencidas.
- `administration`: gestión de usuarios y roles, categorías, prioridades, estados y áreas responsables.

### Modified Capabilities

- Ninguna: no existen capabilities previas en `openspec/specs/`.

## Impact

- **OpenSpec:** 5 specs nuevas, `design.md` (arquitectura, modelo de datos, contrato de API, paleta) y `tasks.md` (documento Fase I, diagramas, wireframes, espejo en Jira, registro de uso de IA).
- **Documentación:** `docs/fase-1/` (informe y assets) y `ENTREGABLE_FASE1_GRUPO4.docx` en Times New Roman 11, con portada de integrantes del Grupo 4.
- **Jira:** épicas e historias espejo en el proyecto `G4TCW`, con labels por fase y trazabilidad a los escenarios.
- **Código:** este change no modifica código; la línea base habilita el change `prototipo-navegable` (prototipo HTML/CSS/JS con API simulada) y la construcción full-stack de la Fase II.
- **Cronograma:** Fase I (Semana 8); habilita el MVP end-to-end de la Semana 12.
