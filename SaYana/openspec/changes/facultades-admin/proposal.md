# Change: Facultades como opción aparte de Administración

## Why

La gestión de facultades estaba dentro del mantenimiento de Katu; debe ser una sección propia de Administración.

## What Changes

- Página `/admin/facultades` con el CRUD de facultades/dependencias (solo ADMIN global).
- Ítem **Facultades** en el sidebar de Administración y en las acciones rápidas.
- Se retira la pestaña “Facultades” del mantenimiento de Katu (queda con 4 pestañas).

## Impact

- Affected specs: `facultades-admin`.
- Frontend: `pages/admin/Facultades.jsx`, `App.jsx`, `AppSidebar`, `Breadcrumbs`, `AccionesRapidas`, `KatuMantenimiento`.
- E2E: `verify-katu-admin` (11); evidencia 58.
