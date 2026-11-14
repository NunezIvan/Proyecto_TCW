# Spec Delta: Landing pública SaYana

## Purpose

Página pública de entrada al ecosistema que presenta la identidad SaYana, sus módulos y dirige a cada audiencia hacia su flujo de acceso.

## ADDED Requirements

### Requirement: Landing con identidad y módulos

La landing DEBE mostrar el hero con la identidad SaYana (chacana guinda y dorada) y presentar los módulos Katu, Kipu y Kancha con sus propósitos, siendo accesible sin sesión. Historia: como visitante, quiero una página de inicio con la identidad SaYana para entender el ecosistema.

#### Scenario: Visita pública
- **DADO** que un visitante no autenticado abre la raíz del sitio
- **CUANDO** la página carga
- **ENTONCES** ve el hero con la identidad SaYana
- **Y** ve los tres módulos con sus descripciones y llamadas a la acción

#### Scenario: Vista responsive
- **DADO** que el visitante abre la landing desde un dispositivo móvil
- **CUANDO** la página carga
- **ENTONCES** el contenido se adapta sin desbordes ni pérdida de secciones

### Requirement: Ruteo por audiencia

La landing DEBE ofrecer dos rutas de acceso claras: comunidad UNMSM (SSO institucional) y público externo (DNI/RUC); cada selección DEBE llevar al flujo de acceso correspondiente. Historia: como visitante, quiero elegir cómo ingresar según mi vínculo con la universidad.

#### Scenario: Selección de comunidad UNMSM
- **DADO** que el visitante elige la ruta "Comunidad UNMSM"
- **CUANDO** continúa
- **ENTONCES** llega al flujo de inicio de sesión institucional

#### Scenario: Selección de público externo
- **DADO** que el visitante elige la ruta "Público externo"
- **CUANDO** continúa
- **ENTONCES** llega al registro o inicio de sesión con DNI/RUC

### Requirement: Redirección de usuarios autenticados

Un usuario con sesión activa que abra la landing DEBE ser redirigido al hub o ver un acceso directo a su panel, sin repetir el flujo de acceso. 

#### Scenario: Usuario autenticado abre la landing
- **DADO** que el usuario tiene una sesión activa
- **CUANDO** abre la raíz del sitio
- **ENTONCES** el sistema lo redirige al hub
- **Y** no le solicita credenciales nuevamente
