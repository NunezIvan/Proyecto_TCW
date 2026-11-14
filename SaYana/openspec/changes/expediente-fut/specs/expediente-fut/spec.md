# expediente-fut Specification (delta)

## ADDED Requirements

### Requirement: Expediente con unidades y ruta

Kipu DEBE gestionar cada solicitud como un expediente con unidad actual, responsable, fecha límite y ruta configurable por trámite, sin salir de la facultad.

#### Scenario: Primera unidad y plazo
- **DADO** una nueva solicitud de un trámite con ruta
- **CUANDO** se registra
- **ENTONCES** queda en la primera unidad, con responsable opcional y fecha límite calculada en días hábiles

#### Scenario: Derivación
- **DADO** una solicitud en una unidad intermedia con sus documentos vistos
- **CUANDO** el responsable la deriva
- **ENTONCES** pasa al siguiente paso de la ruta, se registra el movimiento y se notifica a la unidad destino y al solicitante

#### Scenario: Devolución y asignación
- **DADO** un expediente en una unidad con paso anterior
- **CUANDO** el supervisor lo devuelve o asigna a un responsable
- **ENTONCES** se actualiza la unidad o el responsable, se registra el movimiento y se notifica

### Requirement: Notas y traza pública

El staff DEBE disponer de notas internas y el solicitante DEBE ver únicamente los movimientos públicos.

#### Scenario: Nota interna
- **DADO** una solicitud en revisión
- **CUANDO** el staff agrega una nota interna
- **ENTONCES** la nota queda visible solo para la unidad actual y supervisores/administradores

#### Scenario: Traza del solicitante
- **DADO** un expediente derivado
- **CUANDO** el solicitante abre la solicitud
- **ENTONCES** ve las unidades y movimientos públicos, sin notas internas

### Requirement: SLA y mantenimiento

La ruta DEBE tener plazos por paso y el administrador DEBE configurar unidades, personal y rutas.

#### Scenario: Alerta de vencimiento
- **DADO** un expediente cuya fecha límite venció
- **CUANDO** se ejecuta la revisión diaria
- **ENTONCES** se notifica al responsable o a la unidad actual

#### Scenario: Editor de ruta
- **DADO** un trámite de la facultad
- **CUANDO** el administrador edita su ruta
- **ENTONCES** solo puede elegir unidades de la misma facultad y define el plazo de cada paso
