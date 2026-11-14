# Proposal: Correcciones de experiencia del shell

## Why

Tras la primera versión del shell se identificaron ajustes de experiencia: las notificaciones viven como una sección del menú en lugar de un acceso inmediato, el menú lateral usa íconos genéricos para las aplicaciones, el conmutador de aplicaciones del header compite con la navegación lateral, el inicio es una página plana sin anuncios ni acciones, al abrir un modal el fondo sigue haciendo scroll, y el cambio de sección no tiene una transición a la altura de la identidad del ecosistema.

## What Changes

- **Notificaciones en modal**: la campana del header abre un **modal** con la bandeja y el contador; se retira del menú lateral y se elimina la ruta dedicada.
- **Menú "Aplicaciones" con la marca de cada app**: cada ítem usa el símbolo propio de la aplicación (no un ícono genérico) y muestra, al pasar el cursor, un **popover con el logo completo y una descripción breve** en el color del subsistema.
- **Sin conmutador en el header**: se elimina el botón de cambio de aplicación y el launcher; el cambio de aplicación queda en el **panel lateral** y en **⌘K**. El **módulo activo** se indica en el **breadcrumb** (punto de color + nombre) y en el resaltado del panel.
- **Inicio enriquecido**: **carrusel de anuncios** (novedades/avisos) y **acciones rápidas por subsistema**.
- **Fix de scroll**: al abrir un modal u overlay, el fondo **no** debe desplazarse.
- **Transición de navegación**: al seleccionar una sección, una animación **a pantalla completa** con el degradado del color del subsistema, el **logo completo** y la greca/chacana (incluida SaYana), respetando `prefers-reduced-motion`.
- **Fuera de alcance**: vistas por rol, administración avanzada y módulos (changes propios).

## Capabilities

### New Capabilities

- `hub-inicio`: carrusel de anuncios y acciones rápidas por subsistema en la página de inicio.
- `hub-transiciones`: animación de transición al seleccionar una sección del menú.

### Modified Capabilities

- `hub-navegacion`: el cambio de aplicación ocurre desde el panel lateral con transición; el módulo activo se indica en breadcrumb y panel; se añade la información de la aplicación al pasar el cursor.
- `hub-servicios`: la bandeja de notificaciones pasa a un modal abierto desde la campana del header.
- `shell-navegacion`: las acciones universales del header incluyen el modal de notificaciones y ya no incluyen el conmutador de aplicaciones.
- `shell-conmutador`: se retira el launcher; la paleta ⌘K es la vía de teclado para cambiar de aplicación.

## Impact

- **Frontend**: `layout/` (topbar, sidebar), `components/` (modal de notificaciones, popover de aplicación, carrusel, transición), `pages/HubHome.jsx`, `lib/` (anuncios, transición, scroll-lock), `theme/`.
- **Eliminados**: `components/Launcher.jsx`, `pages/Notifications.jsx` y la ruta `/notificaciones`.
- **Verificación**: actualizar `verify-5x`, `verify-6x`, `verify-9x` y añadir `verify-home`.
