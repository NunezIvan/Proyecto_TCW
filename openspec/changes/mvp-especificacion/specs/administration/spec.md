# Spec Delta: Administración de usuarios y catálogos

## Purpose

Permite administrar usuarios, roles y catálogos (categorías, prioridades, estados y áreas responsables) que el resto del sistema consume.

## ADDED Requirements

### Requirement: Gestión de usuarios y roles

El Administrador DEBE poder crear, editar, desactivar y reactivar usuarios, así como asignar y cambiar roles; un correo duplicado DEBE rechazarse y un usuario no Administrador no DEBE acceder a esta gestión. Historia: como administrador, quiero gestionar usuarios y roles para mantener la plataforma operativa.

#### Scenario: Alta de usuario
- **DADO** que el administrador completa los datos de un usuario nuevo
- **CUANDO** confirma el alta
- **ENTONCES** el sistema crea el usuario con el rol seleccionado

#### Scenario: Correo duplicado
- **DADO** que ya existe un usuario con el correo indicado
- **CUANDO** el administrador intenta crear otro usuario con ese correo
- **ENTONCES** el sistema rechaza el alta con un mensaje de validación

#### Scenario: Gestión por rol no autorizado
- **DADO** que un supervisor intenta administrar usuarios
- **CUANDO** envía la petición
- **ENTONCES** el sistema deniega el acceso con error de autorización

### Requirement: Catálogo de categorías

El Administrador DEBE gestionar categorías con nombre único; una categoría asociada a solicitudes no DEBE eliminarse, solo desactivarse.

#### Scenario: Creación de categoría
- **DADO** que el administrador indica un nombre de categoría válido y no repetido
- **CUANDO** confirma la creación
- **ENTONCES** el sistema registra la categoría como activa

#### Scenario: Eliminación de categoría en uso
- **DADO** que una categoría tiene solicitudes asociadas
- **CUANDO** el administrador intenta eliminarla
- **ENTONCES** el sistema rechaza la eliminación
- **Y** ofrece desactivarla

### Requirement: Catálogo de prioridades y estados

El sistema DEBE permitir configurar las prioridades disponibles y los estados del flujo; los estados en uso no DEBEN eliminarse y las prioridades DEBEN mantener un identificador y orden de urgencia.

#### Scenario: Configuración de prioridad
- **DADO** que el administrador crea una prioridad con nombre y orden
- **CUANDO** confirma la creación
- **ENTONCES** la prioridad queda disponible para nuevas solicitudes

#### Scenario: Eliminación de estado en uso
- **DADO** que un estado del flujo tiene solicitudes asociadas
- **CUANDO** el administrador intenta eliminarlo
- **ENTONCES** el sistema rechaza la operación con un mensaje de validación

### Requirement: Áreas responsables

El Administrador DEBE gestionar las áreas responsables y su asociación a categorías para dirigir las solicitudes al equipo correcto.

#### Scenario: Asociación de área a categoría
- **DADO** que existe un área responsable activa
- **CUANDO** el administrador la asocia a una categoría
- **ENTONCES** las nuevas solicitudes de esa categoría quedan vinculadas al área

#### Scenario: Asociación con área inactiva
- **DADO** que un área responsable está inactiva
- **CUANDO** el administrador intenta asociarla a una categoría
- **ENTONCES** el sistema rechaza la asociación con un mensaje de validación
