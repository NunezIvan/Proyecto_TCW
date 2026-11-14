# Proposal: Shell e identidad SaYana

## Why

El área autenticada del ecosistema se percibe genérica: superficies blancas y formales, un menú lateral que no se puede ocultar (el botón no funciona en escritorio), un menú que muestra opciones que el rol del usuario no puede usar, y un conmutador de aplicaciones básico. Además no existe perfil de usuario ni modo oscuro, y quedan referencias al contexto académico dentro del frontend.

Este change rediseña el **shell** del sistema y le da **identidad SaYana**, sentando la base visual y de interacción para el resto del rediseño (vistas por rol, administración y módulos).

## What Changes

- **Shell según patrón de plataforma** (referencia Carbon/Atlassian): header global (toggle del panel, marca, búsqueda ⌘K, utilidades), **panel izquierdo colapsable** y **conmutador anclado** a un ícono reservado.
- **Fix del panel**: el botón colapsa/expande la barra en escritorio (riel de íconos) y abre drawer en móvil, con persistencia.
- **Identidad SaYana dentro del app**: superficies marfil, guinda/dorado, chacana y greca como detalle decorativo, color contextual por aplicación. Se acabó el "todo blanco".
- **Modo oscuro suave** (carbón con matiz guinda) con toggle en utilidades y persistencia; paridad de tokens claro/oscuro.
- **Conmutador nuevo**: launcher de fichas (chacana, acento por app) **+ command palette ⌘K** con búsqueda, recientes y atajos.
- **Perfil**: menú de usuario y página de perfil (datos, contacto, seguridad con cambio de contraseña, sesiones y preferencias).
- **Limpieza**: se retiran las menciones al contexto académico del frontend.
- **Backend**: endpoints de perfil (`GET/PUT /api/hub/profile`, `PUT /api/hub/profile/password`, `GET /api/hub/profile/sessions`).
- **Fuera de alcance**: vistas por rol (change propio), administración avanzada (change propio) y módulos preliminares (change propio).

## Capabilities

### New Capabilities

- `shell-navegacion`: header global, panel izquierdo colapsable, breadcrumbs y progreso de ruta.
- `shell-tema`: tema claro/oscuro (carbón guinda) con persistencia y paridad de tokens.
- `shell-conmutador`: launcher de aplicaciones y command palette ⌘K.
- `shell-perfil`: menú de usuario y página de perfil con seguridad y sesiones.
- `shell-identidad`: identidad visual SaYana dentro del área autenticada.

### Modified Capabilities

- Ninguna: la línea base de Fase II permanece intacta; este change es de experiencia del shell.

## Impact

- **Frontend**: `layout/` (topbar, sidebar, footer), `components/` (launcher, command palette, menú de perfil), `pages/` (perfil), `lib/` (tema, prefs), `theme/` (tokens claro/oscuro), `public/themes/`.
- **Backend**: `hubidentity` (perfil y sesiones) + pruebas.
- **Dependencias**: `cmdk` (command palette).
- **Documentación**: `SaYana/DESIGN.md` como fuente de diseño.
