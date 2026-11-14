# Spec Delta: Identidad visual (correcciones)

## MODIFIED Requirements

### Requirement: Identidad de marca en el área autenticada

El área autenticada DEBE expresar la identidad SaYana (superficies marfil, guinda y dorado, motivos andinos de baja opacidad) y NO DEBE mostrar referencias al contexto académico del desarrollo. La **greca andina DEBE ser un motivo continuo** que rodea las tarjetas como **marco en los cuatro lados**, y en **modo oscuro** las tarjetas del ecosistema DEBEN adoptar superficies oscuras para mantener el texto legible. Historia: como usuario, quiero sentir que estoy dentro del ecosistema SaYana.

#### Scenario: Superficies de marca
- **DADO** que el usuario navega por el sistema autenticado
- **CUANDO** observa las pantallas
- **ENTONCES** las superficies usan marfil y acentos de marca
- **Y** no aparece blanco puro ni referencias al desarrollo

#### Scenario: Detalle andino decorativo
- **DADO** que el usuario observa las pantallas del sistema
- **CUANDO** revisa encabezados y tarjetas
- **ENTONCES** la chacana aparece como detalle decorativo de baja opacidad
- **Y** la greca rodea las tarjetas como un marco continuo de cuatro lados

#### Scenario: Modo oscuro legible
- **DADO** que el usuario activa el modo oscuro
- **CUANDO** observa las tarjetas del ecosistema
- **ENTONCES** las tarjetas usan superficies oscuras
- **Y** los textos se mantienen legibles
