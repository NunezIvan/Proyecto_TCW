# ajustes-ui Specification (delta)

## ADDED Requirements

### Requirement: Controles compactos y sin scroll encadenado

Los controles de formulario DEBEN tener una escala compacta y los overlays DEBEN contener su scroll sin desplazar la página, bloqueando el body cuando corresponda.

#### Scenario: Dropdown y filtros
- **DADO** la página de Trámites
- **CUANDO** se revisan los filtros
- **ENTONCES** el buscador y el dropdown tienen la misma altura y los íconos +/− quedan centrados

#### Scenario: Modal abierto
- **DADO** un modal o el drawer de mantenimiento abierto
- **CUANDO** se hace scroll dentro
- **ENTONCES** la página de fondo no se desplaza y el body queda bloqueado

### Requirement: Imágenes por categoría y mini-carrito

Los servicios y packs DEBEN mostrar una imagen según su categoría (u override del administrador) y el carrito DEBE ofrecer una vista rápida antes de la página completa.

#### Scenario: Card con imagen
- **DADO** un servicio de una categoría
- **CUANDO** se lista
- **ENTONCES** muestra la imagen de esa categoría

#### Scenario: Mini-carrito
- **DADO** un carrito con ítems
- **CUANDO** se hace click en el icono del carrito
- **ENTONCES** se abre un popup con ítems y total, y “Ver carrito” navega a la página del carrito

#### Scenario: Mini-carrito abierto por hover
- **DADO** el mini-carrito abierto al pasar el cursor por el icono
- **CUANDO** el cursor se mueve del icono al panel
- **ENTONCES** el panel permanece abierto

### Requirement: Detalle de servicio y pack

Las tarjetas de Katu DEBEN abrir el detalle al hacer click (sin botón/link “Detalle”) y el detalle DEBE permitir elegir cantidad y agregar al carrito o comprar de inmediato.

#### Scenario: Abrir detalle desde la tarjeta
- **DADO** una tarjeta de servicio o pack
- **CUANDO** se hace click (o Enter/Espacio) sobre ella
- **ENTONCES** se abre el detalle correspondiente y el botón de agregar de la tarjeta no navega

#### Scenario: Cantidad y acciones
- **DADO** el detalle de un servicio o pack
- **CUANDO** se ajusta la cantidad (máx. 200) y se elige una acción
- **ENTONCES** “Agregar al carrito” suma la cantidad y “Comprar ahora” navega al carrito

### Requirement: Borrado de notificaciones

El sistema DEBE permitir eliminar una notificación o todas las del usuario.

#### Scenario: Limpiar notificaciones
- **DADO** una bandeja con notificaciones
- **CUANDO** se pulsa “Limpiar”
- **ENTONCES** la bandeja queda vacía y el contador en cero


### Requirement: Controles y diálogos consistentes

Las listas desplegables de filtros DEBEN incluir una opción "Todos/Todas" seleccionable, los iconos de búsqueda DEBEN quedar centrados en su campo y los diálogos DEBEN caber en el viewport sin desbordar, incluso con filas de ámbitos.

#### Scenario: Filtros con opción general
- **DADO** un historial o bandeja con filtros
- **CUANDO** se abre un desplegable de origen, estado o tipo
- **ENTONCES** la primera opción es la general ("Todos"/"Todas") y el filtro se puede limpiar

#### Scenario: Controles alineados y modales contenidos
- **DADO** la búsqueda del historial y el modal de usuarios con ámbitos
- **CUANDO** se muestran en una pantalla angosta
- **ENTONCES** el icono de búsqueda queda centrado, el modal cabe en el ancho y la fila de ámbitos envuelve sin desbordar


### Requirement: Tarjetas de entrada y paginación

Las tarjetas de entrada DEBEN usar el color del subsistema (degradado verde en Katu y azul en Kipu) sin recolorear las tarjetas de contenido, y la paginación DEBE compartir el formato "‹ Página X de Y · N resultados ›" con el acento del subsistema.

#### Scenario: Heroes por subsistema
- **DADO** las páginas de Katu y Kipu
- **CUANDO** se muestra su tarjeta de entrada
- **ENTONCES** Katu usa el degradado verde y Kipu el azul, y las tarjetas de trámites conservan su superficie neutra

#### Scenario: Paginación con acento
- **DADO** un catálogo con más resultados que el tamaño de página
- **CUANDO** se muestra el paginador
- **ENTONCES** aparece "Página X de Y · N resultados" con flechas y numeración en el acento del subsistema

#### Scenario: Sin huecos y scroll al inicio
- **DADO** un catálogo de dos columnas con tarjetas de distinta altura
- **CUANDO** se recorre y se abre un detalle
- **ENTONCES** las columnas se acomodan sin espacios vacíos y el scroll vuelve al inicio mostrando "Volver al catálogo"
