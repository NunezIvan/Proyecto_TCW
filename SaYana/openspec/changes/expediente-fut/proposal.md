# Change: Expediente y FUT dentro de la facultad

## Why

Kipu funcionaba con una bandeja única por facultad: no había unidad actual, responsable, derivaciones ni plazos. Se necesita un expediente con FUT que recorra Mesa de Partes, Grados y Decanato dentro de la misma facultad.

## What Changes

- **Unidades por facultad** y personal asignado.
- **Rutas configurables** por trámite con plazo en días hábiles.
- **Expediente**: unidad actual, responsable, fecha límite y movimientos públicos/internos.
- **Derivación, devolución, toma y asignación** con permisos por unidad.
- **Notas internas** para el staff; el solicitante solo ve la traza pública.
- **SLA**: fecha límite, semáforo y alertas diarias.
- **Mantenimiento**: pestaña Unidades y rutas con dependencias, personal y ruta por trámite.

## Impact

- Affected specs: `expediente-fut`.
- Backend: `V27__expediente_fut.sql`, entidades/repositorios de dependencias, rutas, movimientos, notas y feriados; `SolicitudKipuService`, `KipuAdminService`, `KipuSlaJob`.
- Frontend: Bandeja por unidad, detalle con expediente/movimientos/notas, diálogos de derivación/devolución/asignación y pestaña Unidades y rutas.
- Tests: backend 96; E2E 281 en 21 scripts (`verify-expediente-fut`, `verify-tupa-publico`); evidencia 108–112.
