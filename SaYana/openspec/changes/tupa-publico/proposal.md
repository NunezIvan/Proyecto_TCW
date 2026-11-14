# Change: TUPA público, versiones y reportes

## Why

El catálogo de Kipu solo era visible con sesión, los documentos reemplazados se perdían y no había una exportación para la mesa de partes. Se necesita transparencia y trazabilidad documental.

## What Changes

- **TUPA público** sin sesión con búsqueda, filtro por facultad, requisitos, cronograma y plantillas descargables.
- **Versiones de documentos** por requisito, conservando cada archivo con autor y fecha.
- **Reporte CSV** de solicitudes visibles para la bandeja.

## Impact

- Affected specs: `tupa-publico`.
- Backend: `V28__requisito_versiones.sql`; `KipuPublicoController`, `KipuCatalogoService`, versiones de requisitos y CSV.
- Frontend: `/kipu/tupa`, historial de versiones en el detalle y botón Exportar CSV.
- Tests: backend 98; E2E 297 en 23 scripts (`verify-tupa-publico`, `verify-ticket-reembolso`, `verify-kancha`); evidencia 112–118.
