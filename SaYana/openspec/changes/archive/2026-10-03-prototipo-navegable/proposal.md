# Proposal: Prototipo navegable con API simulada (Fase I)

## Why

La Fase I exige, como evidencia del primer desarrollo, un prototipo navegable en HTML, CSS y JavaScript que demuestre formularios, validaciones, manipulación del DOM y una primera interacción con APIs simuladas. Las specs del MVP ya están definidas en el change `mvp-especificacion`; este change no cambia comportamiento especificado, solo lo demuestra de punta a punta con datos simulados.

## What Changes

- Se crea `prototype/` con las pantallas del MVP en HTML/CSS/JS vanilla: login, registro, nueva solicitud, listado con filtros, detalle con timeline de estados, dashboard y administración de catálogos.
- Se implementan validaciones de formularios (campos obligatorios, formato de correo, archivos) y manipulación del DOM (render de listas, filtros, renderizado condicional por rol).
- Se agrega una API simulada con `json-server` (`prototype/mock/db.json` + rutas) y consumo con `fetch` (login, registrar solicitud, listar, cambiar estado, comentar).
- Se genera evidencia: capturas del flujo login → registrar → ver → cambiar estado, checklist de validaciones y actualización de las secciones 11-12 del informe.
- **Fuera de alcance:** backend real (Spring Boot), React, MySQL, autenticación real con JWT y despliegue; todo eso corresponde a la Fase II/III.

## Capabilities

### New Capabilities

- Ninguna. Este change implementa demostrativamente las capabilities ya especificadas en `mvp-especificacion` (`auth`, `service-requests`, `request-management`, `dashboard`, `administration`).

### Modified Capabilities

- Ninguna. No hay cambios de comportamiento especificado; por eso el change declara `skip_specs: true` en su `.openspec.yaml`.

## Impact

- **Código:** nuevo directorio `prototype/` (HTML/CSS/JS + mocks); no toca `frontend/` ni `backend/` futuros.
- **Documentación:** `docs/fase-1/assets/` (capturas de evidencia) y secciones 11-12 del informe; regeneración de `ENTREGABLE_FASE1_GRUPO4.docx`.
- **OpenSpec:** sin deltas de specs; el change se archiva sin modificar la línea base.
- **Jira:** nuevas tareas del prototipo se reflejan bajo la épica correspondiente o como tarea de entrega.
- **Cronograma:** Fase I (Semana 8); es el insumo de la demo parcial.
