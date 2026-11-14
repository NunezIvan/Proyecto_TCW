# Change: Kipu v1 — trámites en línea y mesa de partes

## Why

Kipu era un placeholder. Se implementa una primera versión funcional basada en el MAT de la UNMSM (referencias en `informes/fuentes/referencias/mat`), adaptada al diseño SaYana.

## What Changes

- **Catálogo** de trámites por facultad (categorías, tipo TUPA/No TUPA, búsqueda, disponibilidad y cronograma).
- **Detalle** con requisitos y **plantillas/anexos** descargables; **tasa informativa con enlace a Katu**.
- **Solicitud** (wizard de 3 pasos) con **archivos reales privados** (PDF/JPG/PNG ≤2 MB) y **timeline**.
- **Mis trámites/Solicitudes** y corrección cuando está OBSERVADO.
- **Mesa de partes** (TECNICO/SUPERVISOR) con Aprobar/Observar/Rechazar y notificaciones KIPU.
- **Mantenimiento de Kipu** en `/admin/mantenimiento`: Trámites y Requisitos/Plantillas, acotado por facultad.
- Estados `REGISTRADO → OBSERVADO/CORREGIDO → APROBADO/RECHAZADO`.

## Impact

- Affected specs: `kipu-v1`.
- Backend: `V17__kipu_tramites.sql`; paquete `kipu` (dominio, repos, servicios, controladores, documentos); `PermisoService` (solicitar/atender/mantener/editar); `SolicitudNotificacionProvider`; tests (96).
- Frontend: `lib/kipu.js`; `MODULE_MENUS.kipu`; páginas Catálogo, Detalle, Mis trámites, Solicitud, Bandeja; wizard; mantenimiento Kipu; `theme/kipu.css`.
- E2E: `verify-kipu` (9); suite 190/190 en 16 scripts; evidencia 75–82.
