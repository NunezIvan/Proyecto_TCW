# Spec Delta: Dashboard de indicadores

## Purpose

Provee indicadores agregados de la atención de solicitudes para que supervisores y administradores tomen decisiones basadas en datos.

## ADDED Requirements

### Requirement: Indicadores de solicitudes

El sistema DEBE mostrar, para el rango de fechas seleccionado, el total de solicitudes registradas, pendientes y atendidas, desglosadas por categoría, prioridad y responsable. Historia: como supervisor, quiero visualizar indicadores de atención para tomar decisiones.

#### Scenario: Visualización correcta
- **DADO** que un supervisor autenticado abre el dashboard con un rango de fechas
- **CUANDO** el rango contiene solicitudes
- **ENTONCES** el sistema muestra los conteos por categoría, prioridad y responsable
- **Y** respeta el rango seleccionado

#### Scenario: Rango sin datos
- **DADO** que el rango de fechas seleccionado no contiene solicitudes
- **CUANDO** el supervisor carga el dashboard
- **ENTONCES** el sistema muestra los indicadores en cero sin errores

#### Scenario: Acceso no autorizado
- **DADO** que un estudiante autenticado intenta abrir el dashboard
- **CUANDO** envía la petición
- **ENTONCES** el sistema deniega el acceso con error de autorización

### Requirement: Indicadores de tiempo y cumplimiento

El sistema DEBE calcular el tiempo promedio de atención, el porcentaje de solicitudes resueltas y el número de solicitudes vencidas del periodo consultado.

#### Scenario: Cálculo con datos
- **DADO** que existen solicitudes resueltas y vencidas en el periodo
- **CUANDO** el supervisor consulta los indicadores de tiempo
- **ENTONCES** el sistema muestra el tiempo promedio, el porcentaje de resueltas y las vencidas

#### Scenario: Periodo sin solicitudes resueltas
- **DADO** que el periodo no tiene solicitudes resueltas
- **CUANDO** el supervisor consulta los indicadores
- **ENTONCES** el sistema muestra el promedio como "sin datos"
- **Y** no genera errores

### Requirement: Actualización de indicadores

Los indicadores DEBEN reflejar los cambios de estado al momento de la consulta o tras el refresco de la vista.

#### Scenario: Refresco tras cambio de estado
- **DADO** que una solicitud cambió de estado mientras el dashboard estaba abierto
- **CUANDO** el supervisor refresca el dashboard
- **ENTONCES** los indicadores reflejan el nuevo estado
