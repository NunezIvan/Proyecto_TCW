# ENTREGABLE FASE I — Informe del Proyecto

**Sistema Web Inteligente para la Gestión Integral de Servicios Universitarios**

- **Grupo:** 4
- **Curso:** Taller de Construcción de Software (TCW) — Ciclo 6
- **Metodología:** Spec-Driven Development (SDD) con OpenSpec
- **Fecha:** octubre 2026
- **Fuente:** este informe se genera a partir de la especificación línea base (`openspec/specs/`) y los artefactos del change `mvp-especificacion` (archivado) y se exporta a `ENTREGABLE_FASE1_GRUPO4.docx` en Times New Roman 11.

---

## 1. Problema

Actualmente, muchas solicitudes universitarias (mantenimiento, incidencias de infraestructura, soporte informático, trámites administrativos y reservas de ambientes) se gestionan mediante correos, formularios, llamadas telefónicas o sistemas independientes. Esto genera:

- Pérdida o duplicación de solicitudes.
- Falta de seguimiento y ausencia de trazabilidad.
- Dificultad para conocer quién es responsable de cada atención.
- Poca información sobre tiempos de atención.
- Dificultad para medir la calidad del servicio.
- Falta de indicadores para la toma de decisiones.

*Fuente: `docs/propuesta-proyecto_taller.md` (sección 2) y `proposal.md`.*

## 2. Justificación

Se requiere una plataforma web única que permita registrar, gestionar, priorizar, atender y monitorear solicitudes de servicio, garantizando usabilidad, seguridad, calidad, rendimiento y disponibilidad, con indicadores que apoyen la toma de decisiones. El proyecto demuestra el ciclo completo de construcción de software: **especificar → diseñar → construir → integrar → probar → asegurar → desplegar → monitorear → mejorar**.

Esta Fase I entrega el análisis, la especificación, la arquitectura preliminar y los wireframes que serán la línea base del MVP full-stack de la Fase II.

*Fuente: `docs/propuesta-proyecto_taller.md` (secciones 2, 3 y 6) y `proposal.md`.*

## 3. Usuarios

| Rol | Funciones principales |
|---|---|
| Estudiante | Registra consultas y solicitudes; consulta su historial. |
| Docente / personal administrativo | Solicita servicios (mismo flujo de solicitante). |
| Técnico | Atiende las solicitudes asignadas, comenta y adjunta evidencias. |
| Supervisor | Asigna, prioriza y supervisa; visualiza indicadores. |
| Administrador | Gestiona usuarios, roles, categorías, prioridades, estados y áreas. |

*Fuente: `docs/propuesta-proyecto_taller.md` (Módulo 1) y `openspec/specs/auth/spec.md`.*

## 4. Alcance

**Dentro del alcance (MVP):**

1. Autenticación con roles (Estudiante, Técnico, Supervisor, Administrador).
2. Registro de solicitudes con código único, categoría, descripción, ubicación, prioridad y evidencias.
3. Gestión con flujo de estados: Registrada → En evaluación → Asignada → En atención → Resuelta → Cerrada.
4. Dashboard de indicadores (conteos, tiempos, porcentajes, vencidas).
5. Administración de usuarios, roles y catálogos (categorías, prioridades, estados, áreas).

**Fuera del alcance del MVP:** notificaciones y reserva de ambientes con calendario (previstas como extensiones para Fase III), GraphQL/gRPC/webhooks, aplicación móvil y reportes exportables. La recuperación de contraseña queda como opcional.

*Fuente: `docs/propuesta-proyecto_taller.md` (sección 4) y `proposal.md` (What Changes).*

## 5. Requerimientos

Los requerimientos viven como specs verificables en la línea base `openspec/specs/` (20 requisitos con escenarios Gherkin, capturados en el change `mvp-especificacion` y archivados):

| Capability | Requisitos |
|---|---|
| `auth` | Registro de usuario · Inicio de sesión · Autorización por roles · Auditoría de acceso |
| `service-requests` | Registro de solicitud · Código único · Consulta del historial propio · Evidencias adjuntas |
| `request-management` | Transiciones de estado controladas · Asignación de responsable · Comentarios y evidencias · Cierre de solicitudes · Historial de trazabilidad |
| `dashboard` | Indicadores de solicitudes · Indicadores de tiempo y cumplimiento · Actualización de indicadores |
| `administration` | Gestión de usuarios y roles · Catálogo de categorías · Catálogo de prioridades y estados · Áreas responsables |

Validación de la especificación: `openspec validate --strict` sin errores antes de archivar el change.

## 6. Épicas

| Épica | Jira | Spec |
|---|---|---|
| Fase II — Autenticación | G4TCW-80 | `specs/auth/spec.md` |
| Fase II — Registro de solicitudes | G4TCW-5 | `specs/service-requests/spec.md` |
| Fase II — Gestión de solicitudes | G4TCW-6 | `specs/request-management/spec.md` |
| Fase II — Dashboard | G4TCW-7 | `specs/dashboard/spec.md` |
| Fase II — Administración | G4TCW-8 | `specs/administration/spec.md` |

## 7. Historias de usuario

| Jira | Historia |
|---|---|
| G4TCW-9 | Como estudiante, quiero registrarme para acceder al sistema. |
| G4TCW-10 | Como usuario registrado, quiero iniciar sesión para acceder a mis funciones según mi rol. |
| G4TCW-11 | Como administrador, quiero controlar permisos por rol para proteger la información. |
| G4TCW-12 | Como administrador, quiero una bitácora de accesos para detectar incidentes. |
| G4TCW-13 | Como estudiante, quiero registrar una solicitud para informar un problema de mi facultad (incluye código único). |
| G4TCW-15 | Como estudiante, quiero consultar el estado de mis solicitudes para saber cómo avanza. |
| G4TCW-16 | Como estudiante, quiero adjuntar evidencias para respaldar mi solicitud. |
| G4TCW-17 | Como supervisor, quiero que el flujo de estados sea controlado para asegurar trazabilidad. |
| G4TCW-18 | Como supervisor, quiero asignar solicitudes para distribuir la carga del equipo. |
| G4TCW-19 | Como técnico, quiero comentar y adjuntar evidencias para dejar trazabilidad de la atención. |
| G4TCW-20 | Como supervisor, quiero cerrar solicitudes resueltas para finalizar su ciclo de vida. |
| G4TCW-21 | Como supervisor, quiero ver el historial completo de una solicitud para auditar su atención. |
| G4TCW-22 | Como supervisor, quiero visualizar indicadores de atención para tomar decisiones. |
| G4TCW-23 | Como supervisor, quiero conocer tiempos y cumplimiento para evaluar el servicio. |
| G4TCW-24 | Como supervisor, quiero que los indicadores reflejen el estado actual. |
| G4TCW-25 | Como administrador, quiero gestionar usuarios y roles para mantener la plataforma operativa. |
| G4TCW-26 | Como administrador, quiero gestionar las categorías para clasificar las solicitudes. |
| G4TCW-27 | Como administrador, quiero configurar prioridades y estados para adaptar el flujo. |
| G4TCW-28 | Como administrador, quiero gestionar áreas responsables para dirigir las solicitudes al equipo correcto. |

## 8. Criterios de aceptación (Gherkin)

Cada historia tiene sus escenarios en formato Gherkin (Dado/Cuando/Entonces/Y), con camino feliz y casos de error/validación, en dos lugares sincronizados:

- **Fuente de verdad:** `openspec/specs/<capability>/spec.md` (línea base).
- **Espejo de gestión:** descripción de cada historia en Jira (G4TCW-9 a G4TCW-28; 19 historias).

Ejemplo (historia G4TCW-13, spec `service-requests`):

```gherkin
Escenario: Registro correcto
  Dado que el estudiante está autenticado y la categoría existe y está activa
  Cuando registra una solicitud con todos los datos obligatorios
  Entonces el sistema guarda la solicitud
  Y genera un código único
  Y muestra el estado "Registrada"

Escenario: Datos incompletos
  Dado que el estudiante está registrando una solicitud
  Cuando omite un campo obligatorio
  Entonces el sistema muestra un mensaje de validación
  Y no registra la solicitud
```

En Fase III estos escenarios se ejecutarán como pruebas de aceptación con Cucumber.

## 9. Arquitectura preliminar

**Stack:** React + JavaScript (SPA) ↔ API REST Spring Boot por capas (controller → service → repository, DTOs y validaciones) ↔ MySQL. Docker y CI/CD en Fase III.

**Decisiones clave** (detalle en `design.md`):

- Monorepo (`frontend/`, `backend/`, `prototype/`, `docs/`, `openspec/`).
- Autenticación JWT con roles; contraseñas con hash.
- Código de solicitud `SOL-<año>-<secuencia>`; catálogos que no se eliminan en uso.
- SLA de vencimiento por prioridad (Crítica 1, Alta 2, Media 5, Baja 10 días hábiles).
- Paleta "Institucional azul" (`#2563EB` primario, `#F59E0B` acento) con colores semánticos por estado.

**Diagramas** (fuentes en `docs/fase-1/arquitectura/`):

![C4-1 Contexto](arquitectura/c4-contexto.png)

![C4-2 Contenedores](arquitectura/c4-contenedores.png)

![ERD](arquitectura/erd.png)

![Secuencia login](arquitectura/sec-login.png)

![Secuencia cambio de estado](arquitectura/sec-estado.png)

**Contrato REST inicial** (resumen; completo en `design.md`): `/api/auth/*`, `/api/requests` (POST/GET, `/{codigo}`, `/status`, `/assign`, `/comments`, `/evidences`, `/close`), `/api/dashboard/summary`, `/api/admin/*`; errores uniformes `{ error: { code, message, details } }`.

## 10. Wireframes / Mockups

Wireframes low-fi en **SVG** (desktop 1280x800 y móvil 390x780), generados de forma reproducible con `scripts/generate-wireframes.mjs` y rasterizados a PNG 2x con `scripts/svg2png.mjs` (apoyo de IA, revisado por el equipo). Inventario de 8 pantallas con ambas vistas:

### 1. Login

![Login desktop](assets/wireframes/01-login-desktop.png)

![Login móvil](assets/wireframes/01-login-mobile.png)

### 2. Registro

![Registro desktop](assets/wireframes/02-registro-desktop.png)

![Registro móvil](assets/wireframes/02-registro-mobile.png)

### 3. Nueva solicitud

![Nueva solicitud desktop](assets/wireframes/03-nueva-solicitud-desktop.png)

![Nueva solicitud móvil](assets/wireframes/03-nueva-solicitud-mobile.png)

### 4. Listado con filtros

![Listado desktop](assets/wireframes/04-listado-desktop.png)

![Listado móvil](assets/wireframes/04-listado-mobile.png)

### 5. Detalle con timeline

![Detalle desktop](assets/wireframes/05-detalle-desktop.png)

![Detalle móvil](assets/wireframes/05-detalle-mobile.png)

### 6. Dashboard

![Dashboard desktop](assets/wireframes/06-dashboard-desktop.png)

![Dashboard móvil](assets/wireframes/06-dashboard-mobile.png)

### 7. Administración de catálogos

![Catálogos desktop](assets/wireframes/07-catalogos-desktop.png)

![Catálogos móvil](assets/wireframes/07-catalogos-mobile.png)

### 8. Usuarios y roles

![Usuarios desktop](assets/wireframes/08-usuarios-roles-desktop.png)

![Usuarios móvil](assets/wireframes/08-usuarios-roles-mobile.png)

> Revisión de usabilidad con heurísticas de Nielsen: pendiente del equipo (tarea 5.3). Los SVG editables viven en `docs/fase-1/assets/wireframes/`.

## 11. Prototipo

Change `prototipo-navegable` (archivado): prototipo funcional HTML/CSS/JS vanilla en `prototype/` con formularios, validaciones, manipulación del DOM y `fetch` contra una API simulada (`json-server`). Demuestra el flujo login → registrar solicitud → consultar → cambiar estado sin backend real.

- **Estructura:** `index.html`, `css/styles.css`, `js/api.js`, `js/app.js`, `mock/db.json`, `README.md`.
- **Usuarios demo:** estudiante@tcw.edu / tecnico@tcw.edu / supervisor@tcw.edu / admin@tcw.edu (password `12345678`).
- **Ejecución:** `npx json-server --watch prototype/mock/db.json --port 3001` + `npx serve prototype -l 8080`.
- **Implementado:** login y registro con validaciones, sesión en `localStorage`, menú por rol, registro de solicitudes con código `SOL-2026-XXXX`, listado con filtros, detalle con timeline/comentarios/evidencias, transiciones de estado válidas (bloquea saltos inválidos), asignación, cierre, dashboard y administración simplificada.
- **Evidencia:** 9 capturas del flujo en `docs/fase-1/assets/evidencia-prototype/` (login, listado, filtro aplicado, formulario, solicitud registrada, detalle con timeline, dashboard, acciones de supervisor, catálogos y usuarios), generadas con `scripts/capture-evidence.mjs` (navegador headless).

## 12. Evidencia del primer desarrollo

**Trazabilidad** (épica → historias → spec línea base):

| Capability | Épica (Jira) | Historias (Jira) | Spec (línea base) |
|---|---|---|---|
| `auth` | G4TCW-80 | G4TCW-9 a G4TCW-12 | `openspec/specs/auth/spec.md` |
| `service-requests` | G4TCW-5 | G4TCW-13, G4TCW-15, G4TCW-16 | `openspec/specs/service-requests/spec.md` |
| `request-management` | G4TCW-6 | G4TCW-17 a G4TCW-21 | `openspec/specs/request-management/spec.md` |
| `dashboard` | G4TCW-7 | G4TCW-22 a G4TCW-24 | `openspec/specs/dashboard/spec.md` |
| `administration` | G4TCW-8 | G4TCW-25 a G4TCW-28 | `openspec/specs/administration/spec.md` |

**Checklist de evidencia:**

- [x] Change OpenSpec `mvp-especificacion` completo, validado y archivado; 5 capabilities en la línea base (`openspec/specs/`).
- [x] Repositorio GitHub `Proyecto_TCW` con commits de la especificación.
- [x] Jira: backlog por fases (18 épicas, 19 historias con Gherkin, tareas de implementación Backend/Frontend y extensiones futuras).
- [x] Diagramas de arquitectura (fuentes + PNG).
- [x] Wireframes exportados (SVG + PNG, desktop y móvil); revisión de usabilidad pendiente del equipo.
- [x] `ENTREGABLE_FASE1_GRUPO4.docx` generado (TNR 11, portada con integrantes, índice, diagramas y wireframes).
- [x] Prototipo funcional y capturas del flujo (`docs/fase-1/assets/evidencia-prototype/`, 9 capturas).
- [x] Registro de uso de IA (`docs/fase-1/registro-ia.md`).
- [ ] Revisión final del equipo y entrega en classroom.
