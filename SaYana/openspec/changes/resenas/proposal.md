# Change: Reseñas de atención y observación sin adjuntos

## Why

Kipu y Kancha no tenían una forma común de medir la satisfacción después de cerrar un flujo. Además, Kipu impedía observar o rechazar una solicitud cuando el solicitante no había adjuntado ningún archivo, porque la validación dependía de que existiera al menos un requisito observado. El equipo incorporó reseñas compartidas, lectura consolidada para el staff y métricas de satisfacción, pero no las registró como change OpenSpec.

## What Changes

- **Reseñas compartidas Kipu/Kancha** con calificación de 1 a 5, comentario y actualización idempotente por usuario.
- **Autoría estricta:** solo el usuario que registró la solicitud, reserva o incidencia puede crear o editar su reseña.
- **Lectura del staff:** técnico, supervisor y administrador acceden a una bandeja consolidada de reseñas según su facultad/ámbito; el solicitante no accede a la bandeja.
- **Privacidad del detalle:** el resumen de reseñas solo es visible para el propietario o para staff del ámbito correspondiente.
- **Kipu sin adjuntos:** una solicitud sin archivos puede observarse con una observación escrita o rechazarse con motivo; `VISTO` sigue exigiendo archivo.
- **Dashboard:** métricas de cantidad, promedio y distribución de reseñas en Resumen, Kipu y Kancha, respetando fecha y facultad.
- **Frontend:** estrellas vacías iniciales, selección/hover, etiquetas, formularios responsive, pestañas de reseñas en bandejas y paneles de satisfacción.
- **Infra local:** scripts de reconstrucción Docker para Windows.

## Impact

- Affected specs: `resenas` (nueva), `kipu-v1` (observación), `kancha-v1` (reseñas), `dashboard` (satisfacción).
- Backend: migración `V33__resenas.sql`; módulo `shared/resenas`; cambios en `SolicitudKipuService`, `KanchaService` y dashboard.
- Frontend: `Resenas.jsx`, `ResenasBandeja.jsx`, `lib/resenas.js`, `SolicitudDetalle`, `Kancha` y `Dashboard`.
- Tests: `ResenaApiTest` (6 originales + cobertura adicional) y pruebas focalizadas de Kipu; suite backend completa por validar.
- La funcionalidad no se despliega en producción hasta resolver la infraestructura y ejecutar la verificación local.

## Notes

El PR original fue mergeado sin un change OpenSpec. Este change formaliza el comportamiento ya implementado y las correcciones de privacidad/validación detectadas durante la verificación.
