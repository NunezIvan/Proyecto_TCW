# Spec Delta: Tema del shell

## Purpose

Soporte de tema claro y oscuro del ecosistema, con identidad SaYana y paridad visual.

## ADDED Requirements

### Requirement: Modo oscuro suave

El sistema DEBE ofrecer un modo oscuro "carbón con matiz guinda" (no negro puro), conmutable desde el header, que preserve la legibilidad (contraste AA) y la identidad de marca. Historia: como usuario, quiero un modo oscuro cómodo que siga sintiéndose SaYana.

#### Scenario: Activar modo oscuro
- **DADO** que el usuario está en el sistema con tema claro
- **CUANDO** activa el modo oscuro desde el header
- **ENTONCES** la interfaz cambia a superficies carbón con matiz guinda
- **Y** los textos mantienen contraste suficiente

#### Scenario: Preferencia recordada
- **DADO** que el usuario activó el modo oscuro
- **CUANDO** recarga el sistema o vuelve más tarde
- **ENTONCES** el sistema conserva el modo oscuro

### Requirement: Paridad de tokens

Cada token de superficie y texto DEBE tener su equivalente en el tema oscuro, de modo que los componentes se vean correctos en ambos temas. 

#### Scenario: Componentes consistentes
- **DADO** que el usuario alterna entre tema claro y oscuro
- **CUANDO** observa tarjetas, tablas, formularios y diálogos
- **ENTONCES** todos mantienen jerarquía y contraste en ambos temas
