# Change: Revisión documental por requisito en Kipu

## Why

La revisión de Kipu era global: solo se podía observar la solicitud completa con una única observación y no quedaba constancia de qué documentos había visto el revisor. Esto impedía observar documentos puntuales y exigir su reemplazo antes de corregir.

## What Changes

- **Revisión por documento** con estados `PENDIENTE`, `VISTO` y `OBSERVADO`, revisor y fecha.
- **Observación por documento** con comentario (máx. 500) y **resumen consolidado** al observar la solicitud.
- **Vista previa** de PDF/JPG/PNG dentro de la app, además de la descarga.
- **Reglas de cierre**: aprobar solo si todos los documentos están vistos; observar solo con al menos un documento observado; rechazar con motivo.
- **Corrección bloqueada** hasta reemplazar los documentos observados; al reemplazar, el requisito vuelve a `PENDIENTE`.
- **Bandeja** con avance documental (`x/y vistos · obs.`) y filtro “Con observaciones”.
- Notificación y evento de timeline **solo al finalizar** la revisión, con el resumen consolidado.

## Impact

- Affected specs: `revision-documentos` (nueva), `kipu-v1` (mesa de partes).
- Backend: migraciones `V20__revision_documentos.sql` y `V21__normalizar_aprobados_previos.sql`; `SolicitudKipuService`, `KipuController`, DTOs y repositorio de requisitos.
- Frontend: `SolicitudDetalle`, `Bandeja`, `lib/kipu.js` y estilos de Kipu.
- Tests: backend 90; E2E 259 en 19 scripts (nuevo `verify-revision-documentos`); evidencia 96–107.
