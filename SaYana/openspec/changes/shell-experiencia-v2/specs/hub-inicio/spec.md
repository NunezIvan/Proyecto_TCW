# Spec Delta: Inicio del hub

## Purpose

Página de inicio del área autenticada con un banner de anuncios y acciones rápidas por subsistema.

## ADDED Requirements

### Requirement: Banner de anuncios

La página de inicio DEBE mostrar un **banner grande** con un carrusel de anuncios donde cada slide contiene **una imagen de fondo con overlay, el logo, un título, un texto y una llamada a la acción dentro**; el banner DEBE ser navegable (flechas e indicadores) y adaptarse a móvil. Historia: como usuario, quiero enterarme de las novedades del ecosistema al entrar.

#### Scenario: Visualizar el banner
- **DADO** que el usuario abre la página de inicio
- **CUANDO** la página carga
- **ENTONCES** ve un banner grande con imagen y texto dentro de cada anuncio
- **Y** puede avanzar o retroceder entre los anuncios

#### Scenario: Responsive del banner
- **DADO** que el usuario abre el inicio en un dispositivo móvil
- **CUANDO** la página carga
- **ENTONCES** el banner se adapta sin desbordes y mantiene imagen y texto

### Requirement: Acciones rápidas por subsistema

La página de inicio DEBE ofrecer acciones rápidas agrupadas por subsistema (SaYana, Katu, Kipu, Kancha), mostrando solo las disponibles para el rol y marcando las que aún no están habilitadas. 

#### Scenario: Acciones por subsistema
- **DADO** que el usuario abre la página de inicio
- **CUANDO** observa las acciones rápidas
- **ENTONCES** ve las acciones agrupadas por subsistema
- **Y** las no habilitadas aparecen marcadas como próximas
