# Change: Katu — "Para ti", imágenes y mantenimiento

## Why

Katu v1 listaba el catálogo completo en una sola vista ("Catálogo") sin personalización ni imágenes, y no existía forma de mantener los servicios/packs/categorías/precios desde la aplicación. Se necesita una portada **"Para ti"** con recomendaciones, soporte de **imágenes** por servicio y pack, y un **mantenimiento** con roles para administrar el catálogo.

## What Changes

- **Portada "Para ti"** (reemplaza "Catálogo" en la navegación): saludo con la facultad, **recomendados con precio de facultad**, **los más pedidos** y **packs**, con el catálogo completo debajo.
- **Navegación del módulo**: `Para ti · Trámites · Packs` (se elimina "Catálogo").
- **Imágenes** en servicios y packs: subida desde el mantenedor, servido público y render en cards/detalle con placeholder por categoría.
- **Mantenimiento Katu** (`/admin/katu`): CRUD de **Servicios**, **Packs** (con ítems), **Categorías** y **Precios por facultad**, con **activar/desactivar**, eliminación controlada y **subida/cambio de imagen**.
- **Roles**: `ADMINISTRADOR` edita; `SUPERVISOR` solo lectura (UI y API).

## Impact

- Affected specs: `katu-para-ti`, `katu-admin`.
- Affected code:
  - Backend: migración `V13` (`katu_pack.imagen`, `katu_orden_item.servicio_id`), `OrdenItemRepository`, `KatuAdminService`/`KatuAdminController`, `KatuImagenService`, `WebConfig`, `SecurityConfig`, DTOs y `KatuCatalogoService.paraTi`.
  - Frontend: `pages/katu/{ParaTi,CatalogoLista,Tramites}.jsx`, `components/katu/{KatuCard,PackCard}.jsx`, `pages/admin/KatuAdmin.jsx` + tabs, `lib/{katu,katuAdmin}.js`, `moduleMenu.js`, `App.jsx`, `AppSidebar.jsx`, `theme/katu.css`.
