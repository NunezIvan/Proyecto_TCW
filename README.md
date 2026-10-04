# Proyecto TCW — Grupo 4

Sistema Web Inteligente para la Gestión Integral de Servicios Universitarios.

## Descripción

Aplicación web full-stack para registrar, gestionar, priorizar, atender y monitorear solicitudes de servicio universitarias (mantenimiento, incidencias de infraestructura, soporte informático, solicitudes administrativas y reservas de ambientes), con seguimiento de requerimientos, asignación de responsables, estados y prioridades, notificaciones e indicadores de atención.

- **Curso:** Taller de Construcción de Software (TCW) — Ciclo 6
- **Grupo:** 4
- **Jira:** proyecto `G4TCW` (GRUPO4_TCW)
- **Cronograma (4 fases):** Fase I diseño y prototipo · Fase II MVP full-stack · Fase III APIs, nube, DevOps, seguridad y testing · Fase IV calidad, performance, observabilidad y entrega

## Estructura del repositorio

```text
Proyecto_TCW/
  assets/
    diagrams/      # diagramas de arquitectura (C4, ERD y secuencias)
    mockups/       # wireframes de las 8 pantallas (desktop y movil)
    evidence/      # evidencia del prototipo funcional
  informes/        # entregables (el PDF del entregable esta versionado)
  openspec/        # especificacion y cambios del proyecto
  prototype/       # Fase I: prototipo funcional HTML/CSS/JS con API simulada
  frontend/        # Fase II: React (pendiente)
  backend/         # Fase II: Spring Boot (pendiente)
```

## Stack

- **Frontend:** React + JavaScript moderno, HTML/CSS responsive
- **Backend:** Spring Boot por capas, API REST
- **Base de datos:** MySQL
- **Seguridad:** JWT, autorización por roles, OWASP, secretos por variables de entorno
- **DevOps:** Git, Docker, CI/CD, cloud (Fase III)
- **Observabilidad:** logs, métricas, trazas (OpenTelemetry en Fase IV)

## Diagramas de arquitectura

Modelo C4 en tres niveles (contexto, contenedores y componentes), más el modelo de datos y las secuencias clave.

![C4-1 Contexto](assets/diagrams/c4-contexto.png)

![C4-2 Contenedores](assets/diagrams/c4-contenedores.png)

![C4-3 Componentes backend](assets/diagrams/c4-componentes-backend.png)

![C4-3 Componentes frontend](assets/diagrams/c4-componentes-frontend.png)

![ERD](assets/diagrams/erd.png)

![Secuencia login](assets/diagrams/sec-login.png)

![Secuencia cambio de estado](assets/diagrams/sec-estado.png)

## Mockups (wireframes)

| Pantalla | Desktop | Móvil |
|---|---|---|
| Login | ![Login desktop](assets/mockups/01-login-desktop.png) | ![Login móvil](assets/mockups/01-login-mobile.png) |
| Registro | ![Registro desktop](assets/mockups/02-registro-desktop.png) | ![Registro móvil](assets/mockups/02-registro-mobile.png) |
| Nueva solicitud | ![Nueva solicitud desktop](assets/mockups/03-nueva-solicitud-desktop.png) | ![Nueva solicitud móvil](assets/mockups/03-nueva-solicitud-mobile.png) |
| Listado con filtros | ![Listado desktop](assets/mockups/04-listado-desktop.png) | ![Listado móvil](assets/mockups/04-listado-mobile.png) |
| Detalle con timeline | ![Detalle desktop](assets/mockups/05-detalle-desktop.png) | ![Detalle móvil](assets/mockups/05-detalle-mobile.png) |
| Dashboard | ![Dashboard desktop](assets/mockups/06-dashboard-desktop.png) | ![Dashboard móvil](assets/mockups/06-dashboard-mobile.png) |
| Administración de catálogos | ![Catálogos desktop](assets/mockups/07-catalogos-desktop.png) | ![Catálogos móvil](assets/mockups/07-catalogos-mobile.png) |
| Usuarios y roles | ![Usuarios desktop](assets/mockups/08-usuarios-roles-desktop.png) | ![Usuarios móvil](assets/mockups/08-usuarios-roles-mobile.png) |

## Prototipo funcional (Fase I)

```bash
npx json-server --watch prototype/mock/db.json --port 3001
npx serve prototype -l 8080
```

Usuarios demo (password `12345678`): estudiante@tcw.edu · tecnico@tcw.edu · supervisor@tcw.edu · admin@tcw.edu

### Evidencia del prototipo

| Login | Listado |
|---|---|
| ![Login](assets/evidence/01-login.png) | ![Listado](assets/evidence/02-listado-estudiante.png) |
| Filtro aplicado | Formulario |
| ![Filtro](assets/evidence/02b-listado-filtrado.png) | ![Formulario](assets/evidence/03-nueva-solicitud.png) |
| Solicitud registrada | Detalle con timeline |
| ![Registrada](assets/evidence/04-solicitud-registrada.png) | ![Detalle](assets/evidence/05-detalle-timeline.png) |
| Dashboard | Acciones de supervisor |
| ![Dashboard](assets/evidence/06-dashboard-supervisor.png) | ![Acciones](assets/evidence/07-detalle-acciones-supervisor.png) |
| Catálogos | Usuarios y roles |
| ![Catálogos](assets/evidence/08-catalogos-admin.png) | ![Usuarios](assets/evidence/09-usuarios-admin.png) |

## Entregables

- `informes/ENTREGABLE_FASE1_GRUPO4.pdf` — informe de Fase I en Times New Roman 11, con portada de los integrantes del Grupo 4 (versionado).
- `informes/PROPUESTA_PROYECTO_TALLER.pdf` — propuesta del proyecto del curso (local).
