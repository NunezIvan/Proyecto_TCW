# Design: Especificación del MVP (Fase I)

## Context

Proyecto greenfield: solo existen `docs/propuesta-proyecto_taller.md`, la configuración de OpenSpec y los MCPs (Jira `G4TCW`, GitHub `Proyecto_TCW`). No hay código aún. El stack, el alcance y las restricciones vienen de la propuesta y del `context` del proyecto; ver `proposal.md` para la motivación.

Este diseño fija la **arquitectura preliminar**, el **modelo de datos**, el **contrato inicial de la API**, la **paleta/UI** y la **estrategia de seguridad, pruebas y observabilidad** que servirán de línea base para el change `prototipo-navegable` y para la Fase II (React + Spring Boot + MySQL).

## Goals / Non-Goals

**Goals:**

- Definir la arquitectura de la solución y el layout del repositorio.
- Fijar el modelo de datos relacional y las reglas de integridad del MVP.
- Definir el contrato REST inicial (recursos, métodos, DTOs, códigos HTTP) alineado a las 5 specs.
- Fijar la identidad visual (paleta, tipografía de UI) y el inventario de pantallas a wireframear.
- Definir el enfoque de seguridad (OWASP), pruebas y observabilidad por fase.

**Non-Goals:**

- No incluye implementación (código) ni el prototipo navegable: eso ocurre en `prototipo-navegable` y en la Fase II.
- No incluye despliegue, CI/CD ni infraestructura cloud (Fase III), solo su estrategia.
- No incluye notificaciones, reserva de ambientes con calendario, recuperación de contraseña ni reportes exportables.

## Decisions

### D1. Layout monorepo

```text
Proyecto_TCW/
  openspec/        # SDD: specs, changes, config
  docs/            # propuesta, informe Fase I, assets (wireframes, diagramas)
  prototype/       # Fase I: HTML/CSS/JS + API simulada
  frontend/        # Fase II: React
  backend/         # Fase II: Spring Boot
  docker-compose.yml (Fase II)
```

**Rationale:** un solo repositorio simplifica trazabilidad (specs ↔ código ↔ commits), CI y la entrega del curso. **Alternativa descartada:** dos repos (front/back) por simplicidad de despliegue, pero complica la trazabilidad de una entrega académica.

### D2. Arquitectura por capas

```text
React SPA --HTTPS--> API REST (Spring Boot) --> MySQL
                     controller -> service -> repository
                     DTOs de entrada/salida + validaciones
```

**Rationale:** es el stack obligatorio de la propuesta y demuestra separación de responsabilidades. **Alternativas descartadas:** Next.js full-stack y plantillas server-side (fuera del stack exigido).

### D3. Autenticación con JWT

Token JWT stateless con claims `sub` (usuario), `rol` y expiración corta; roles: Estudiante, Técnico, Supervisor, Administrador. La sesión expirada obliga a reautenticarse (la recuperación de contraseña queda fuera del MVP). **Rationale:** REST stateless y requisito explícito "JWT o sesión". **Alternativa considerada:** sesión con cookie de servidor (más fácil de revocar, pero peor encaje con API REST).

### D4. Modelo de datos

```mermaid
erDiagram
  ROL ||--o{ USUARIO : tiene
  AREA ||--o{ CATEGORIA : agrupa
  USUARIO ||--o{ SOLICITUD : registra
  CATEGORIA ||--o{ SOLICITUD : clasifica
  PRIORIDAD ||--o{ SOLICITUD : prioriza
  ESTADO ||--o{ SOLICITUD : "estado actual"
  USUARIO ||--o{ SOLICITUD : "responsable"
  SOLICITUD ||--o{ HISTORIAL_ESTADO : audita
  SOLICITUD ||--o{ COMENTARIO : contiene
  SOLICITUD ||--o{ EVIDENCIA : adjunta
```

| Entidad | Campos clave |
|---|---|
| `usuario` | id, nombre, email (único), password_hash, rol_id, activo, creado_en |
| `rol` | id, nombre (Estudiante/Técnico/Supervisor/Administrador) |
| `area` | id, nombre (único), activa |
| `categoria` | id, nombre (único), area_id, activa |
| `prioridad` | id, nombre, orden, activa |
| `estado` | id, nombre, orden (flujo), activo |
| `solicitud` | id, codigo (único), usuario_id, categoria_id, prioridad_id, estado_id, responsable_id, descripcion, ubicacion, fecha_registro, fecha_cierre |
| `historial_estado` | id, solicitud_id, estado_anterior_id, estado_nuevo_id, usuario_id, fecha, nota |
| `comentario` | id, solicitud_id, usuario_id, contenido, fecha, visible |
| `evidencia` | id, solicitud_id, archivo, nombre_original, tipo_mime, tamano_bytes, subido_por, fecha |

Reglas: código `SOL-<año>-<secuencia 4 dígitos>`; una categoría/estado en uso no se elimina (se desactiva); `fecha_cierre` se fija al cerrar; vencimiento por SLA fijo según prioridad (Crítica 1 día hábil, Alta 2, Media 5, Baja 10).

### D5. Contrato REST inicial

Prefijo `/api`; payload de error uniforme `{ "error": { "code", "message", "details" } }`.

| Método y ruta | Propósito | Éxito | Errores |
|---|---|---|---|
| `POST /api/auth/register` | Registro | 201 | 400, 409 |
| `POST /api/auth/login` | Inicio de sesión | 200 | 400, 401 |
| `GET /api/auth/me` | Usuario actual | 200 | 401 |
| `POST /api/requests` | Registrar solicitud | 201 | 400, 401, 403 |
| `GET /api/requests?scope=mine|all&estado=&categoria=&prioridad=&responsable=&desde=&hasta=` | Listar/filtrar | 200 | 401, 403 |
| `GET /api/requests/{codigo}` | Detalle + historial | 200 | 401, 403, 404 |
| `POST /api/requests/{codigo}/status` | Cambiar estado | 200 | 400, 403, 404 |
| `POST /api/requests/{codigo}/assign` | Asignar técnico | 200 | 400, 403, 404 |
| `POST /api/requests/{codigo}/comments` | Comentar | 201 | 400, 403, 404 |
| `POST /api/requests/{codigo}/evidences` | Adjuntar evidencia (multipart) | 201 | 400, 403, 413, 415 |
| `POST /api/requests/{codigo}/close` | Cerrar solicitud | 200 | 400, 403, 404 |
| `GET /api/dashboard/summary?desde=&hasta=` | Indicadores | 200 | 401, 403 |
| `CRUD /api/admin/users|categories|priorities|statuses|areas` | Administración | 200/201 | 400, 401, 403, 404, 409 |

DTOs principales: `SolicitudCreateDTO` (categoriaId, descripcion, ubicacion, prioridadId, evidencias[]), `SolicitudResponseDTO` (codigo, estado, prioridad, responsable, fechas), `CambioEstadoDTO` (estado, nota), `AsignacionDTO` (responsableId), `ComentarioDTO` (contenido), `DashboardSummaryDTO` (conteos, tiempos, porcentajes). JSON en camelCase; rutas en inglés; textos de UI en español.

### D6. Frontend y UI

- React con JavaScript moderno, CSS propio y `fetch`; navegación con React Router; sin framework UI pesado (la Fase I usa HTML/CSS/JS puro).
- Paleta A "Institucional azul": primario `#2563EB`, oscuro `#1E3A8A`, acento `#F59E0B`, éxito `#16A34A`, advertencia `#D97706`, peligro `#DC2626`, neutros `#0F172A/#334155/#64748B/#E2E8F0/#F8FAFC`.
- Estados: Registrada `#64748B`, En evaluación `#D97706`, Asignada `#7C3AED`, En atención `#2563EB`, Resuelta `#16A34A`, Cerrada `#334155`. Prioridades: Baja `#16A34A`, Media `#D97706`, Alta `#EA580C`, Crítica `#DC2626`.
- Regla: blanco sobre tonos 600+, contraste AA y estado nunca solo por color (icono + texto).
- Tipografía UI: Inter/Roboto; el informe DOCX usa Times New Roman 11.
- Pantallas a wireframear (Excalidraw): login, registro, nueva solicitud, listado + filtros, detalle + timeline, dashboard, administración de catálogos, usuarios y roles.

### D7. Seguridad (OWASP) y secretos

- Validación de entradas en DTOs y listas blancas para catálogos; mensajes de error sin filtrar datos internos.
- Contraseñas con hash BCrypt; JWT firmado con secreto en variable de entorno; nunca hardcode.
- Autorización por rol en cada endpoint (principio de mínimo privilegio); CORS restringido; HTTPS en todos los ambientes desplegados.
- Bitácora de accesos y auditoría de cambios de estado; límite de intentos de login (Fase III endurece SAST/DAST).

### D8. Pruebas y calidad

- Fase I (prototipo): validaciones manuales + API simulada (`json-server`) + checklist.
- Fase II: unitarias (JUnit + Mockito; Vitest/Jest en frontend), integración (Spring Boot Test + MySQL en Docker), API (RestAssured/Bruno).
- Fase III: aceptación con Cucumber usando los escenarios Gherkin de estas specs; SAST/DAST, carga y estrés.
- Toda prueba generada con IA se revisa y se registra en el "Registro de uso de IA".

### D9. Observabilidad y despliegue (estrategia)

- Backend: Spring Boot Actuator + Micrometer, logs estructurados con correlation-id por petición.
- Fase III: OpenTelemetry (trazas/métricas), monitoreo y alertas; Docker + CI/CD con GitHub Actions; ambientes dev/test/prod.

### D10. Diagramas de arquitectura

Fuentes versionadas en `docs/fase-1/arquitectura/` (PlantUML/Mermaid): contexto (C4-1), contenedores (C4-2), ERD, secuencias de login y cambio de estado. Se exportan a PNG para el informe.

## Risks / Trade-offs

- [JWT sin revocación inmediata] → expiración corta y reautenticación; evaluar refresh tokens en Fase III.
- [Scope de Fase II en 4 semanas] → construir por vertical slices (auth → registro → gestión → dashboard) según los changes previstos.
- [Wireframes low-fi con Excalidraw] → si el docente exige alta fidelidad, migrar a Penpot/Figma sin cambiar las specs.
- [Desincronización Jira ↔ specs] → las specs son la fuente de verdad; Jira es espejo con labels `change:mvp-especificacion`.
- [SLA fijo por prioridad] → valores iniciales definidos en D4; se ajustan por configuración en una fase posterior.
- [MySQL local en Docker aún no instalado] → prerrequisito para Fase II; el prototipo de Fase I no lo necesita.

## Migration Plan

Greenfield: no hay migración de datos. Secuencia de puesta en marcha: (1) repo GitHub + estructura monorepo; (2) change `prototipo-navegable` para el prototipo; (3) en Fase II, `docker-compose` con MySQL y esqueleto Spring Boot + React; (4) CI básico por change.

## Open Questions

- Definición exacta de "solicitud vencida" según calendario (días hábiles vs calendario) — pendiente de confirmación con el docente; no cambia specs ni tareas.
- Proveedor cloud definitivo para Fase III (Render/Railway/Fly.io) — se decide en el change de despliegue.
