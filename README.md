# Proyecto TCW — Grupo 4

Sistema Web Inteligente para la Gestión Integral de Servicios Universitarios.

## Descripción

Aplicación web full-stack para registrar, gestionar, priorizar, atender y monitorear solicitudes de servicio universitarias (mantenimiento, incidencias de infraestructura, soporte informático, solicitudes administrativas y reservas de ambientes).

- **Curso:** Taller de Construcción de Software (TCW) — Ciclo 6
- **Grupo:** 4
- **Metodología:** Spec-Driven Development (SDD) con OpenSpec
- **Jira:** proyecto `G4TCW` (GRUPO4_TCW)
- **Cronograma:** Fase I semana 8 · Fase II semana 12 (MVP full-stack) · Fase III semana 16 (release final)

## Estructura del monorepo

```text
Proyecto_TCW/
  openspec/        # SDD: specs, changes y configuración
  docs/            # propuesta, informe Fase I y assets
    fase-1/
      informe.md             # fuente del entregable
      registro-ia.md         # registro de uso de IA
      arquitectura/          # fuentes y PNG de diagramas
      assets/                # wireframes y evidencia del prototipo
  prototype/       # Fase I: prototipo HTML/CSS/JS con API simulada
  frontend/        # Fase II: React (pendiente)
  backend/         # Fase II: Spring Boot (pendiente)
```

## Stack

- **Frontend:** React + JavaScript moderno, HTML/CSS responsive
- **Backend:** Spring Boot por capas, API REST
- **Base de datos:** MySQL
- **Seguridad:** JWT, autorización por roles, OWASP, secretos por variables de entorno
- **DevOps:** Git, Docker, CI/CD, cloud (Fase III)
- **Observabilidad:** logs, métricas, trazas (OpenTelemetry en Fase III)

## Cómo trabajar con OpenSpec

```bash
openspec list                 # changes activos
openspec status --change mvp-especificacion
openspec validate mvp-especificacion --strict
openspec instructions apply --change mvp-especificacion --json
```

Los changes se capturan con `/opsx-propose`, se implementan con `/opsx-apply` y se cierran con `/opsx-archive`.

## Entregable Fase I

`ENTREGABLE_FASE1_GRUPO4.docx` (Times New Roman 11) generado desde `docs/fase-1/informe.md`, con portada de los integrantes del Grupo 4.
