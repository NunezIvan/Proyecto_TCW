# Tasks

## 1. Fundación de diseño y tokens

- [x] 1.1 Crear `SaYana/DESIGN.md` (lenguaje de diseño en formato DESIGN.md); verificación: el documento existe con tokens de color/tipografía/radios/espaciado y secciones de do's/don'ts.
- [x] 1.2 Implementar tokens de tema claro y oscuro (`data-tema`) con paridad de superficies/textos; verificación: capturas de una página en ambos temas con contraste AA.
- [x] 1.3 Servir los temas de PrimeReact desde `public/themes/` y conmutar el `<link>` del tema; verificación: al cambiar de tema, los componentes de PrimeReact se ven correctos.

## 2. Shell (header y panel)

- [x] 2.1 Implementar el header global con toggle, marca, búsqueda, utilidades (tema, notificaciones, perfil); verificación: las utilidades están disponibles en todas las pantallas autenticadas.
- [x] 2.2 Implementar el panel izquierdo colapsable con persistencia (riel en escritorio, drawer en móvil); verificación: el botón colapsa/expande en escritorio y abre drawer en móvil, y el estado se recuerda.
- [x] 2.3 Añadir breadcrumb y barra de progreso de ruta; verificación: al navegar se muestra la ruta actual y el progreso.

## 3. Tema oscuro

- [x] 3.1 Implementar el toggle de tema con persistencia e inicialización por `prefers-color-scheme`; verificación: el modo elegido se conserva tras recargar.
- [x] 3.2 Ajustar componentes propios (tarjetas, sidebar, tablas, diálogos, formularios) para el tema oscuro; verificación: revisión visual de las pantallas principales en oscuro.

## 4. Conmutador (launcher + ⌘K)

- [x] 4.1 Implementar el launcher de aplicaciones (fichas con color y marca, navegación por teclado, transición); verificación: muestra solo apps permitidas y cambia de aplicación con transición.
- [x] 4.2 Implementar la command palette ⌘K con `cmdk` (grupos, búsqueda, recientes, atajos); verificación: abre con ⌘K/Ctrl+K, filtra, navega con flechas y ejecuta con Enter.

## 5. Perfil

- [x] 5.1 Backend: `GET/PUT /api/hub/profile`, `PUT /api/hub/profile/password`, `GET /api/hub/profile/sessions` con pruebas; verificación: pruebas de API (200/400/401/409).
- [x] 5.2 Frontend: menú de usuario y página de perfil (datos, seguridad, sesiones, preferencias); verificación: editar datos, cambiar contraseña (incluido el error) y ver sesiones.

## 6. Identidad y limpieza

- [x] 6.1 Aplicar la identidad SaYana al shell y a las páginas existentes (marfil, dorado escaso, chacana/greca, acento por app); verificación: capturas del área autenticada con identidad y sin blanco puro.
- [x] 6.2 Retirar las menciones al contexto académico del frontend; verificación: búsqueda sin resultados en `src/`.

## 7. Verificación y evidencia

- [x] 7.1 Actualizar `verify-5x`/`verify-8x` y crear `verify-9x` (panel colapsable, tema oscuro, ⌘K, perfil); verificación: scripts en verde.
- [x] 7.2 Regenerar evidencia (claro/oscuro, shell, perfil) y documentar el shell en el README; verificación: capturas en `assets/evidence/` y README actualizado.
