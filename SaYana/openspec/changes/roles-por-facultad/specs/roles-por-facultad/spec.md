# roles-por-facultad Specification (delta)

## ADDED Requirements

### Requirement: Roles con ámbito de facultad

Cada rol de gestión o atención DEBE ejercerse en una facultad (ámbito) que puede ser distinta de la adscripción del usuario; solo el ADMIN global accede a todas las facultades.

#### Scenario: Técnico adscrito en otra facultad
- **DADO** un técnico adscrito a F0601 con rol TECNICO en F0620
- **CUANDO** inicia sesión
- **ENTONCES** su vista por defecto es F0620 y F0601 no aparece como opción

#### Scenario: Cambio a un ámbito con rol superior
- **DADO** el mismo técnico con SUPERVISOR en F0607
- **CUANDO** cambia la vista a F0607
- **ENTONCES** su vista y capacidades pasan a supervisor y el mantenimiento queda en solo lectura

### Requirement: Vista validada y sin escalada

La “Vista para” DEBE limitarse a los ámbitos permitidos y el backend DEBE ignorar o rechazar una facultad fuera de ámbito, sin cambiar precios ni permisos.

#### Scenario: Parámetro manipulado
- **DADO** un solicitante de F0620
- **CUANDO** solicita el catálogo con `facultad=F0601`
- **ENTONCES** se usa F0620 y el precio no cambia

#### Scenario: Vista persistida inválida
- **DADO** un valor de `sayana.vista` no permitido
- **CUANDO** se recarga la aplicación
- **ENTONCES** la vista vuelve al ámbito permitido

### Requirement: Capacidades por rol y subsistema

Todos los roles DEBEN ver SaYana, Katu, Kipu y Kancha; la compra, el mantenimiento, la gestión de usuarios y el dashboard DEBEN habilitarse según el rol efectivo en la facultad.

#### Scenario: Compra en Katu
- **DADO** un usuario autenticado (incluidos técnico, supervisor y administradores)
- **CUANDO** abre el detalle de un servicio
- **ENTONCES** puede agregar al carrito y comprar (modo prueba del sistema)

#### Scenario: Admin acotado
- **DADO** un ADMIN en F0620
- **CUANDO** abre usuarios o precios
- **ENTONCES** solo ve los de F0620 y no accede a catálogos, roles ni facultades globales

#### Scenario: Empresa sin facultad
- **DADO** una persona jurídica sin facultad
- **CUANDO** consulta el tarifario
- **ENTONCES** ve “Sin facultad” y paga la tarifa externa
