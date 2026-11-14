# tupa-publico Specification (delta)

## ADDED Requirements

### Requirement: TUPA público

Kipu DEBE ofrecer un catálogo público de trámites por facultad, con requisitos, cronograma y plantillas descargables, sin requerir sesión.

#### Scenario: Consultar sin sesión
- **DADO** un visitante sin sesión
- **CUANDO** abre `/kipu/tupa`
- **ENTONCES** ve el catálogo, puede buscar y filtrar por facultad, y descargar plantillas

#### Scenario: Detalle público
- **DADO** un trámite público
- **CUANDO** se abre su detalle
- **ENTONCES** se muestran requisitos, cronograma y plantillas, con CTA para iniciar sesión y solicitar

### Requirement: Versiones y reportes

Kipu DEBE conservar las versiones de los documentos de cada requisito y permitir exportar las solicitudes de la bandeja.

#### Scenario: Reemplazo de documento
- **DADO** un requisito con un archivo cargado
- **CUANDO** el solicitante sube un reemplazo
- **ENTONCES** el archivo anterior queda en el historial con su autor y fecha

#### Scenario: Exportar solicitudes
- **DADO** un usuario de mesa de partes
- **CUANDO** pulsa Exportar CSV
- **ENTONCES** descarga las solicitudes visibles con estado, pago, unidad y plazo
