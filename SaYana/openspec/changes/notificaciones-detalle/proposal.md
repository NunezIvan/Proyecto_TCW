# Change: Historial y detalle de notificaciones por origen

## Why

Las notificaciones solo tenían tipo y mensaje, y no permitían distinguir el subsistema ni ver el detalle de la entidad asociada.

## What Changes

- `notificacion` agrega `subsistema` (KATU/KIPU/KANCHA; nulo = SAYANA), `referencia_tipo` y `referencia_id` (V16).
- Historial en **Cuenta** con filtros y búsqueda.
- **Icono por origen** (logo del subsistema o marca SaYana).
- **Modal de detalle** con filas según tipo/subsistema (comprobante/solicitud) y acción a la entidad.
- El popover de la campana enlaza al historial.

## Impact

- Affected specs: `notificaciones-detalle`.
- Backend: `V16__notificaciones_origen.sql`; `Notificacion`/DTOs; `GET /api/hub/notifications/{id}`; providers `ComprobanteNotificacionProvider`/`SolicitudNotificacionProvider`; `OrdenService` (KATU).
- Frontend: `NotificacionIcono`, `NotificacionDetalleDialog`, página `/notificaciones`, popover y sidebar (Cuenta); `theme/sayana.css`.
- E2E: `verify-notificaciones` (9); evidencia 81–82.
