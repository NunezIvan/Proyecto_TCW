# Design: Correcciones de experiencia del shell

## Context

El shell (change `shell-sayana`) ya aporta header, panel colapsable, tema y perfil. Estas correcciones ajustan la experiencia con base en la revisión del usuario y el lenguaje de `SaYana/DESIGN.md`. Referencias: patrones de notificaciones en modal (popover/panel anclado), conmutadores de ecosistema en el panel lateral (Carbon/Atlassian) y transiciones de producto (Linear).

## Goals / Non-Goals

**Goals**: notificaciones en modal, panel con marca y popover por aplicación, indicador de módulo activo en breadcrumb/panel, inicio con anuncios y acciones rápidas, bloqueo de scroll con modales, transición de navegación.

**Non-Goals**: vistas por rol, administración avanzada, módulos (changes propios).

## Decisions

### D1. Notificaciones en modal
- `NotificacionesProvider` (contexto): `{ items, noLeidas, cargar, marcarLeida }` compartido entre el badge del header y el modal.
- `NotificationsModal` con `Dialog` de PrimeReact (`blockScroll`), cabecera con contador y lista; se elimina la ruta `/notificaciones`, el ítem del menú y la página.
- La campana muestra un **badge** con el número de no leídas.

### D2. Panel "Aplicaciones"
- Cada ítem usa el **símbolo** de la aplicación (`app.logo`).
- **Popover** al pasar el cursor/enfocar: `app.logoCompleto` + `app.descripcion` en el color del subsistema (componente `AppHoverCard`, posicionado junto al ítem).
- `modules.js` añade `logoCompleto`.

### D3. Sin conmutador en el header
- Se elimina el botón de conmutador y `Launcher.jsx`.
- El módulo activo se muestra en el **breadcrumb** (punto de color + nombre) y en el resaltado del panel.
- ⌘K (command palette) sigue permitiendo cambiar de aplicación.

### D4. Inicio enriquecido
- `lib/anuncios.js` (config local) con `{ titulo, texto, color, logo, etiqueta }`.
- `AnunciosCarrusel` con `Carousel` de PrimeReact (responsive, autoplay suave, indicadores).
- `AccionesRapidas`: grupos por subsistema con acciones; las no habilitadas con chip "Próximamente".

### D5. Bloqueo de scroll
- Hook `useBloquearScroll(abierto)` que añade `data-scroll-bloqueado` a `<html>` (`overflow: hidden`) para overlays propios; los `Dialog` usan `blockScroll`.

### D6. Transición de navegación
- `ModuleTransitionProvider` expone `transicionar(destino)`; el panel y la paleta lo invocan antes de navegar.
- Overlay a pantalla completa: degradado del color destino + **logo completo** + greca; barrido + fade (~650 ms); `prefers-reduced-motion` → navegación directa.
- `destino` se deriva de la ruta (Katu/Kipu/Kancha; por defecto SaYana hub).

## Risks / Trade-offs

- [Popover en panel colapsado] → se posiciona a la derecha del ítem; se valida en ambos estados.
- [Badge de notificaciones] → requiere cargar el contador al montar el layout; se refresca al marcar leídas.
- [Tests E2E] → se actualizan `verify-5x`/`verify-6x`/`verify-9x` y se añade `verify-home`.

## Migration Plan

1. Notificaciones (contexto + modal + badge; eliminar página/ruta). 2. Panel (símbolos + popover). 3. Header (quitar conmutador; breadcrumb activo). 4. Inicio (anuncios + acciones). 5. Scroll-lock. 6. Transición. 7. Verificación y evidencia.
