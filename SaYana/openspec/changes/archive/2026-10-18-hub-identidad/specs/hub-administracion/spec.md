# Spec Delta: Administración y dashboard del hub

## Purpose

Administración de usuarios, roles y catálogos transversales del ecosistema, y dashboard con indicadores de uso y atención.

## ADDED Requirements

### Requirement: Gestión de usuarios y roles

El Administrador DEBE poder crear, editar, activar y desactivar usuarios y asignar roles; un correo o documento duplicado DEBE rechazarse y un usuario sin rol de administrador no DEBE acceder a esta gestión. Historia: como administrador, quiero gestionar usuarios y roles del ecosistema.

#### Scenario: Alta de usuario
- **DADO** que el administrador completa los datos de un usuario nuevo
- **CUANDO** confirma el alta
- **ENTONCES** el sistema crea el usuario con el rol seleccionado

#### Scenario: Documento o correo duplicado
- **DADO** que ya existe un usuario con el mismo correo o documento
- **CUANDO** el administrador intenta crear otro con esos datos
- **ENTONCES** el sistema rechaza el alta con un mensaje de validación

#### Scenario: Gestión por rol no autorizado
- **DADO** que un supervisor intenta administrar usuarios
- **CUANDO** envía la petición
- **ENTONCES** el sistema deniega el acceso con error de autorización

### Requirement: Catálogos transversales

El Administrador DEBE gestionar los catálogos base del ecosistema (tipos de documento, perfiles y parámetros generales); un ítem en uso no DEBE eliminarse, solo desactivarse. 

#### Scenario: Creación de ítem de catálogo
- **DADO** que el administrador registra un ítem válido y no repetido
- **CUANDO** confirma la creación
- **ENTONCES** el sistema lo registra como activo

#### Scenario: Eliminación de ítem en uso
- **DADO** que un ítem del catálogo está en uso por registros existentes
- **CUANDO** el administrador intenta eliminarlo
- **ENTONCES** el sistema rechaza la eliminación
- **Y** ofrece desactivarlo

### Requirement: Dashboard de indicadores del hub

El sistema DEBE mostrar indicadores de uso y atención (usuarios por tipo, sesiones, notificaciones emitidas y estado de solicitudes) para Supervisores y Administradores, respetando el rango de fechas consultado. Historia: como supervisor, quiero indicadores del ecosistema para la toma de decisiones.

#### Scenario: Visualización de indicadores
- **DADO** que un supervisor autenticado abre el dashboard del hub
- **CUANDO** el periodo contiene datos
- **ENTONCES** el sistema muestra los indicadores por tipo y rango de fechas

#### Scenario: Acceso no autorizado
- **DADO** que un solicitante intenta abrir el dashboard
- **CUANDO** envía la petición
- **ENTONCES** el sistema deniega el acceso con error de autorización
