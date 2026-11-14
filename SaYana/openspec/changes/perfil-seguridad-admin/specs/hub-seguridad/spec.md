# Spec Delta: Seguridad del usuario

## Purpose

Gestión de dispositivos y sesiones del usuario.

## ADDED Requirements

### Requirement: Dispositivos y sesiones

El sistema DEBE listar las sesiones del usuario con el **dispositivo (tipo, sistema operativo y navegador)**, la **ubicación/IP**, la **última actividad** y una marca de **"Este dispositivo"** para la sesión actual. Historia: como usuario, quiero saber desde qué dispositivos está abierta mi cuenta.

#### Scenario: Ver dispositivos y sesiones
- **DADO** que el usuario abre la sección Seguridad
- **CUANDO** la lista carga
- **ENTONCES** ve sus sesiones con dispositivo, ubicación/IP y última actividad
- **Y** su sesión actual aparece marcada

### Requirement: Cierre de sesiones

El sistema DEBE permitir **cerrar una sesión** y **cerrar todas las demás**, dejando activa la sesión actual. 

#### Scenario: Cerrar una sesión
- **DADO** que el usuario ve sus sesiones
- **CUANDO** cierra una sesión que no es la actual
- **ENTONCES** el sistema la marca como cerrada

#### Scenario: Cerrar las demás
- **DADO** que el usuario tiene varias sesiones abiertas
- **CUANDO** elige cerrar todas las demás
- **ENTONCES** todas las sesiones salvo la actual quedan cerradas
