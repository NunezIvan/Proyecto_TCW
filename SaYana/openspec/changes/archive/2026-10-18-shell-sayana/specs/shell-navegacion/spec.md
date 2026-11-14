# Spec Delta: Navegación del shell

## Purpose

Estructura de navegación del área autenticada: header global, panel de producto colapsable y orientación del usuario.

## ADDED Requirements

### Requirement: Panel de navegación colapsable

El shell DEBE permitir colapsar y expandir el panel de navegación lateral en escritorio (riel de íconos) y abrirlo como drawer en móvil, recordando el estado elegido. Historia: como usuario, quiero ocultar la barra lateral para ganar espacio sin perder el acceso a la navegación.

#### Scenario: Colapsar en escritorio
- **DADO** que el usuario está en el área autenticada en escritorio
- **CUANDO** pulsa el botón de menú del header
- **ENTONCES** el panel se colapsa a un riel de íconos
- **Y** el contenido se expande ocupando el espacio liberado

#### Scenario: Preferencia recordada
- **DADO** que el usuario colapsó el panel
- **CUANDO** recarga el sistema o navega a otra pantalla
- **ENTONCES** el panel permanece colapsado

#### Scenario: Drawer en móvil
- **DADO** que el usuario está en un dispositivo móvil
- **CUANDO** pulsa el botón de menú
- **ENTONCES** el panel se abre como drawer superpuesto
- **Y** se cierra al elegir una opción o tocar fuera

### Requirement: Orientación y progreso

El shell DEBE mostrar la ubicación actual (breadcrumb) y una señal de progreso durante la navegación entre pantallas. 

#### Scenario: Breadcrumb por pantalla
- **DADO** que el usuario navega a una sección del sistema
- **CUANDO** la pantalla carga
- **ENTONCES** el header muestra la ruta de la sección actual

#### Scenario: Progreso de navegación
- **DADO** que el usuario cambia de pantalla
- **CUANDO** la transición está en curso
- **ENTONCES** se muestra una barra de progreso en la parte superior

### Requirement: Acciones universales en el header

El header DEBE ofrecer acceso permanente a la búsqueda global, las notificaciones, el cambio de tema y el menú de usuario. 

#### Scenario: Utilidades disponibles
- **DADO** que el usuario está en cualquier pantalla autenticada
- **CUANDO** observa el header
- **ENTONCES** ve la búsqueda, las notificaciones con contador, el cambio de tema y su menú de usuario
