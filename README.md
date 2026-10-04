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
  informes/        # entregables en PDF (carpeta local, no versionada)
  openspec/        # especificación y cambios del proyecto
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

## Prototipo funcional (Fase I)

```bash
npx json-server --watch prototype/mock/db.json --port 3001
npx serve prototype -l 8080
```

Usuarios demo (password `12345678`): estudiante@tcw.edu · tecnico@tcw.edu · supervisor@tcw.edu · admin@tcw.edu

## Entregables

En `informes/` (local, no versionada por ahora):

- `ENTREGABLE_FASE1_GRUPO4.pdf` — informe de Fase I en Times New Roman 11, con portada de los integrantes del Grupo 4.
- `PROPUESTA_PROYECTO_TALLER.pdf` — propuesta del proyecto del curso.
