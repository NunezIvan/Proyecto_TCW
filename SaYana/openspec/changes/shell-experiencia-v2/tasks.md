# Tasks

## 1. Notificaciones en modal

- [x] 1.1 Crear `NotificacionesProvider` y el badge de no leídas en la campana; verificación: el contador del header refleja las no leídas.
- [x] 1.2 Implementar `NotificationsModal` (`Dialog` con `blockScroll`) con lista y "marcar como leída"; verificación: abrir la campana muestra el modal y marcar reduce el contador.
- [x] 1.3 Eliminar la página `Notifications.jsx`, la ruta `/notificaciones`, el ítem del menú y la entrada del breadcrumb; verificación: búsqueda sin referencias y sin ruta.

## 2. Panel "Aplicaciones"

- [x] 2.1 Usar el símbolo de cada aplicación en el menú y añadir `logoCompleto` a `modules.js`; verificación: cada ítem muestra su símbolo.
- [x] 2.2 Implementar el popover con logo completo y descripción al pasar el cursor/enfocar; verificación: el popover aparece con el color del subsistema.

## 3. Header sin conmutador

- [x] 3.1 Quitar el botón de cambio de aplicación y eliminar `Launcher.jsx`; verificación: el header no muestra el conmutador y el launcher no existe.
- [x] 3.2 Mostrar el módulo activo en el breadcrumb (punto de color + nombre); verificación: al navegar, el breadcrumb indica el módulo con su color.

## 4. Inicio enriquecido

- [x] 4.1 Crear `lib/anuncios.js` y el carrusel de anuncios; verificación: el inicio muestra el carrusel y permite navegar entre anuncios.
- [x] 4.2 Implementar acciones rápidas por subsistema; verificación: se agrupan por subsistema y las no habilitadas se marcan.

## 5. Scroll y transición

- [x] 5.1 Implementar `useBloquearScroll` y aplicar `blockScroll` en los diálogos; verificación: con un modal abierto, la rueda no desplaza el fondo.
- [x] 5.2 Implementar la transición a pantalla completa con logo y color del subsistema al seleccionar en el menú; verificación: se reproduce la transición y se respeta `prefers-reduced-motion`.

## 6. Verificación y evidencia

- [x] 6.1 Actualizar `verify-5x`, `verify-6x`, `verify-9x` y añadir `verify-home`; verificación: scripts en verde.
- [x] 6.2 Regenerar evidencia (inicio, modal, popover, transición) y actualizar README/DESIGN; verificación: capturas en `assets/evidence/`.

## 7. Ajustes de banner, animaciones y fuentes

- [x] 7.1 Reemplazar el bloque de saludo por un banner grande con imagen, texto y CTA dentro; verificación: el inicio muestra el banner (≥300px) con imagen y texto, sin el bloque de saludo.
- [x] 7.2 Añadir la preferencia "Animaciones del ecosistema" (activada por defecto) con interruptor en Perfil → Preferencias; verificación: la transición se ve aunque el SO tenga movimiento reducido y se puede desactivar.
- [x] 7.3 Corregir el error de fuentes eliminando los `@font-face` de "Inter var" de los temas copiados; verificación: consola sin errores de fuentes/red.

## 8. Transición de barras

- [x] 8.1 Reemplazar la transición por barras verticales (dos tonos + logo/nombre) contenidas en el área de contenido y disparar solo al cambiar de subsistema; verificación: anima entre subsistemas (hub↔Katu/Kipu/Kancha) y no dentro del mismo (hub → perfil).
