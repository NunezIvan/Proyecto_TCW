# Change: Mantenimiento global en el sidebar (sin FAB)

## Why

El mantenimiento vivía en un FAB flotante dentro de Katu y se pensaba replicar por subsistema. Se prefiere una **única entrada global** en Administración que permita elegir el subsistema, sin iconos flotantes ni drawers por subsistema.

## What Changes

- Se elimina el **FAB/drawer** de mantenimiento (componente, CSS y bloqueo de scroll).
- Nueva página **`/admin/mantenimiento`** con **selector de subsistemas** (tarjetas con logo y color): Katu (mantenimiento completo: Servicios · Packs · Categorías · Precios · Facultades) y Kipu/Kancha con **“Próximamente”** (seleccionables, con botón para volver a Katu).
- La opción **“Mantenimiento”** aparece en el sidebar para quien puede mantener; `/admin/katu` **redirige** a la nueva página.
- Nueva capacidad `puedeMantener` (hoy = `puedeMantenerKatu`; extensible a Kipu/Kancha).
- La selección de subsistema se conserva en la URL (`?subsistema=katu`).

## Impact

- Affected specs: `mantenimiento-global`.
- Affected code:
  - Frontend: `components/MaintenanceFab.jsx` (eliminado), `layout/AppLayout.jsx`, `pages/admin/KatuAdmin.jsx` (eliminado), nuevo `pages/admin/Mantenimiento.jsx`, `App.jsx`, `layout/AppSidebar.jsx`, `components/Breadcrumbs.jsx`, `components/AccionesRapidas.jsx`, `lib/permisos.js`, `theme/{sayana,katu}.css`.
  - E2E: `verify-ui-ajustes` (18), `verify-vista` (16), `verify-ambitos` (28), `verify-katu-admin` (10); evidencia 58/62/63.
  - Docs: README/DESIGN; `ajustes-ui` (6.2 FAB superado).
