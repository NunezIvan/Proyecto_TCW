# Change: Ajustes de UI — controles, scroll, carrito, notificaciones e imágenes

## Why

Los dropdowns/TreeSelect eran demasiado grandes, los modales encadenaban el scroll a la página, los íconos +/− del carrito quedaban descuadrados, las cards no tenían imágenes propias, el carrito no ofrecía una vista rápida y no se podían borrar notificaciones. Además el subheader usaba el logo completo y mostraba “Mis compras”.

## What Changes

- **Controles compactos**: inputs/dropdowns/TreeSelect más pequeños y alineados (incluye filtros de Trámites).
- **Scroll contenido**: `blockScroll` en los diálogos, `overscroll-behavior: contain` en paneles y drawer, y bloqueo del body con el drawer de mantenimiento.
- **Imágenes por categoría** en servicios y packs (fotos CC reales por categoría con créditos, override del administrador).
- **Detalle clickeable**: la tarjeta completa abre el detalle (sin botón/link “Detalle”), con layout de referencia, metadatos facultad/unidad, cantidad (máx. 200) y acciones “Agregar al carrito”/“Comprar ahora”.
- **Mini-carrito**: el icono abre un popup con ítems/total y “Ver carrito” antes de la página completa.
- **Notificaciones**: borrado individual y “Limpiar todo”.
- **Header de Katu**: símbolo + nombre y sin “Mis compras” (la página sigue accesible desde el mini-carrito).
- **Buscador en el nav** (input inline + botón circular) aplicado a Para ti/Trámites/Packs y **barra de filtros** (`título · pills · Ordenar por`) en el subheader.
- **Estándar de 36 px** para los controles de toda SaYana y **modal “Vista para” compacto** sin salto de scroll.
- **Transición de subsistemas** contenida en el área de contenido (sobre subheader/contenido, sin tapar topbar ni sidebar).

## Impact

- Affected specs: `ajustes-ui`.
- Affected code:
  - Backend: `NotificacionController/Service/Repository` (DELETE).
  - Frontend: `theme/{sayana,katu}.css`, `ModuleHeader.jsx`, `components/katu/{MiniCarrito,KatuCard,PackCard}.jsx`, `NotificationsPopover.jsx`, `lib/{notificaciones,katu,moduleMenu}.js(x)`, `pages/katu/{Carrito,ServicioDetalle,PackDetalle}.jsx`, `pages/admin/katu/*` (blockScroll), `MaintenanceFab.jsx`, `public/brand/katu/*.svg`.
