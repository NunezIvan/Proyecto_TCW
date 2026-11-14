# Tasks — Ajustes de UI

## 1. Controles y paddings
- [x] 1.1 Escala compacta de inputs/dropdowns/TreeSelect.
- [x] 1.2 Filtros de Trámites alineados (buscador/Dropdown/lupa).
- [x] 1.3 Stepper del carrito con botones propios y +/− centrados.

## 2. Scroll
- [x] 2.1 `blockScroll` en diálogos (Vista, carrito y mantenimiento).
- [x] 2.2 `overscroll-behavior: contain` en paneles y drawer; las tablas encadenan al drawer/página.
- [x] 2.3 Bloqueo del body con el drawer abierto.

## 3. Imágenes y carrito
- [x] 3.1 Fotos CC por categoría (1200×675, créditos) + helper `imagenServicio`/`imagenPack`.
- [x] 3.2 Cards y detalles usan la imagen (override del admin incluido).
- [x] 3.3 Mini-carrito con ítems/total y “Ver carrito” (navega a la página).

## 4. Notificaciones y header
- [x] 4.1 `DELETE /api/hub/notifications/{id}` y `DELETE /api/hub/notifications`.
- [x] 4.2 Borrado individual + “Limpiar todo” en el popup.
- [x] 4.3 Header de Katu con símbolo y sin “Mis compras”.

## 5. Buscador, filtros y estándar
- [x] 5.1 Buscador inline en el wrap del nav (todas las secciones) + contexto compartido.
- [x] 5.2 Barra de filtros (título + pills + Ordenar por) en el subheader, sin “Central”.
- [x] 5.3 Estándar de 36 px en controles y modal “Vista para” compacto (`focusOnShow=false`).
- [x] 5.4 Transición fixed contenida en el área de contenido (top/left del área, z-index 1000).

## 6. PDF, FAB y tablas
- [x] 6.1 Vista previa de PDF (wallet + Katu) con visor nativo y descarga.
- [x] 6.2 FAB: hover solo sobre el icono, panel absoluto y click para fijar (reemplazado por `mantenimiento-global`: sin FAB).
- [x] 6.3 La rueda sobre las tablas encadena al drawer/página.
- [x] 6.4 Mini-carrito: puente de hover (como el FAB) para no cerrarse al pasar del icono al panel.

## 7. Detalle de servicio y pack
- [x] 7.1 Tarjetas 100% clickeables (sin botón/link “Detalle”), con teclado y sin propagar el “agregar”.
- [x] 7.2 Vista de detalle estilo referencia: imagen 4:3, badges, código copiable, facultad/unidad, “Incluye” en packs y precio referencial.
- [x] 7.3 Selector de cantidad (máx. 200) y acciones “Agregar al carrito” / “Comprar ahora”.
- [x] 7.4 Verificación E2E (`verify-detalle` 9) y evidencia 69–70.

## 8. Verificación final
- [x] 8.1 Backend 74/74.
- [x] 8.2 E2E total 139/139 (13 scripts; `verify-detalle` 9).
- [x] 8.3 Controles con opción general, icono de búsqueda centrado, diálogos contenidos y filas Kipu/opciones horizontales; suite 192/192 y evidencia 83–87.
- [x] 8.4 Heroes de Katu en verde y Kipu en azul, "Todas las facultades" explícito y paginación compartida con acento; suite 249/249 y evidencia 88–95.
- [x] 8.5 Inicio y ecosistema marcan Katu/Kipu como disponibles; dashboard muestra solicitudes Kipu; suite 297/297.
- [x] 8.3 Build + lint; evidencia 64–70.
