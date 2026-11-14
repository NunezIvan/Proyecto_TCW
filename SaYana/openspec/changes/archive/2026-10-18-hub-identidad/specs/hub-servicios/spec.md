# Spec Delta: Servicios transversales del hub

## Purpose

Servicios compartidos del ecosistema: bandeja central de notificaciones y wallet de comprobantes del usuario.

## ADDED Requirements

### Requirement: Bandeja central de notificaciones

El sistema DEBE listar las notificaciones del usuario (tipo, mensaje, fecha y estado de lectura) con un contador de no leídas, y DEBE permitir marcarlas como leídas. Historia: como usuario, quiero una bandeja central para hacer seguimiento de mis operaciones.

#### Scenario: Listado con contador
- **DADO** que el usuario tiene notificaciones no leídas
- **CUANDO** abre la bandeja central
- **ENTONCES** ve la lista ordenada por fecha
- **Y** ve el contador de no leídas

#### Scenario: Marcar como leída
- **DADO** que el usuario abre una notificación no leída
- **CUANDO** la marca como leída
- **ENTONCES** el sistema actualiza su estado
- **Y** el contador se reduce

### Requirement: Notificación por eventos de módulos

El sistema DEBE generar una notificación en la bandeja del usuario afectado cuando ocurre un evento relevante en cualquier módulo (por ejemplo, cambio de estado de una solicitud o confirmación de un pago). 

#### Scenario: Evento genera notificación
- **DADO** que ocurre un evento relevante para el usuario (cambio de estado)
- **CUANDO** el módulo lo registra
- **ENTONCES** el sistema crea una notificación en su bandeja
- **Y** actualiza el contador de no leídas

### Requirement: Wallet de comprobantes

El sistema DEBE listar los comprobantes del usuario (boleta o factura) con su estado y opción de descarga; si no hay comprobantes DEBE mostrar un estado vacío informativo. Historia: como usuario, quiero mi wallet de comprobantes para consultar mis pagos.

#### Scenario: Wallet con comprobantes
- **DADO** que el usuario tiene comprobantes emitidos
- **CUANDO** abre su wallet
- **ENTONCES** ve la lista con tipo, fecha y estado
- **Y** puede descargar cada comprobante

#### Scenario: Wallet vacía
- **DADO** que el usuario no tiene comprobantes
- **CUANDO** abre su wallet
- **ENTONCES** el sistema muestra un estado vacío con un mensaje informativo
