# Spec Delta: Transiciones del ecosistema

## Purpose

Animación de transición al cambiar de subsistema, contenida en el área de contenido y controlada por una preferencia del usuario.

## ADDED Requirements

### Requirement: Transición de barras al cambiar de subsistema

Al **cambiar de subsistema** (por ejemplo hub → Katu, Katu → Kipu, Katu → hub), el sistema DEBE reproducir una transición de **barras horizontales que se desplazan de derecha a izquierda** con dos tonos del color del subsistema destino, sin logos ni textos. Todas las barras DEBEN **iniciar al mismo tiempo** y **terminar en tiempos distintos** (la primera antes que la segunda, y así sucesivamente). La animación DEBE quedar **contenida en el contenedor principal de la vista** (contenido y pie), mientras el panel lateral y el header permanecen estáticos, y NO DEBE reproducirse al navegar **dentro del mismo subsistema** (por ejemplo hub → Mi perfil). La animación DEBE regirse por la **preferencia "Animaciones del ecosistema"** (activada por defecto), de modo que se vea aunque el sistema operativo tenga activado el movimiento reducido. Historia: como usuario, quiero una transición que me confirme a qué subsistema entro y poder controlarla.

#### Scenario: Cambio de subsistema
- **DADO** que el usuario tiene las animaciones activadas y está en el hub
- **CUANDO** selecciona una aplicación (Katu, Kipu o Kancha)
- **ENTONCES** el área de contenido es cubierta por barras verticales del color del subsistema
- **Y** luego se muestra la aplicación elegida

#### Scenario: Navegación dentro del mismo subsistema
- **DADO** que el usuario está dentro de un subsistema
- **CUANDO** navega a otra pantalla del mismo subsistema (perfil, wallet, administración)
- **ENTONCES** el sistema navega sin reproducir la animación

#### Scenario: Animación contenida
- **DADO** que se reproduce la transición
- **CUANDO** el usuario observa la pantalla
- **ENTONCES** el panel lateral y el header permanecen visibles y estáticos
- **Y** la animación solo cubre el área de contenido

#### Scenario: Animaciones desactivadas
- **DADO** que el usuario desactivó las animaciones del ecosistema
- **CUANDO** cambia de subsistema
- **ENTONCES** el sistema navega directamente sin animación
