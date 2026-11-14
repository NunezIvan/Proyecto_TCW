# Spec Delta: Identidad visual del sistema

## Purpose

Identidad SaYana dentro del área autenticada, alineada al documento de diseño del proyecto.

## ADDED Requirements

### Requirement: Identidad de marca en el área autenticada

El área autenticada DEBE expresar la identidad SaYana (superficies marfil, guinda y dorado, motivos andinos de baja opacidad) y NO DEBE mostrar referencias al contexto académico del desarrollo. Historia: como usuario, quiero sentir que estoy dentro del ecosistema SaYana.

#### Scenario: Superficies de marca
- **DADO** que el usuario navega por el sistema autenticado
- **CUANDO** observa las pantallas
- **ENTONCES** las superficies usan marfil y acentos de marca
- **Y** no aparece blanco puro ni referencias al desarrollo

#### Scenario: Detalle andino decorativo
- **DADO** que el usuario observa las pantallas del sistema
- **CUANDO** revisa encabezados y tarjetas
- **ENTONCES** la chacana y la greca aparecen como detalle decorativo de baja opacidad

### Requirement: Acento contextual por aplicación

Cada aplicación del ecosistema DEBE usar su color representativo como acento dentro de su contexto (Katu verde, Kipu azul, Kancha índigo; hub guinda). 

#### Scenario: Acento de la aplicación activa
- **DADO** que el usuario está dentro de una aplicación
- **CUANDO** observa el shell y sus componentes
- **ENTONCES** el acento corresponde al color de esa aplicación
- **Y** no se mezclan dos acentos en la misma superficie
