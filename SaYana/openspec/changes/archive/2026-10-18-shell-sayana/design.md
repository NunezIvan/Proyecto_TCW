# Design: Shell e identidad SaYana

## Context

El área autenticada actual usa un shell mínimo (topbar + sidebar estático) sin identidad de marca, sin tema oscuro, sin perfil y con un conmutador básico. El proyecto cuenta ahora con `SaYana/DESIGN.md` (lenguaje de diseño en formato DESIGN.md) y con referencias de industria analizadas: Linear (escalera de superficies + hairlines), Supabase (un acento por superficie, ink casi-negro), Carbon/IBM (global header + panel + switcher) y Atlassian (Core → Platform → App; nav en sidebar; topbar de acciones universales).

## Goals / Non-Goals

**Goals**
- Definir el shell (header, panel colapsable, conmutador, perfil) y la identidad visual del área autenticada.
- Definir el sistema de tema claro/oscuro con paridad de tokens.
- Definir los contratos de API de perfil.

**Non-Goals**
- Vistas por rol, administración avanzada y módulos (changes propios).
- Integración real de notificaciones en tiempo real (bandeja existente).

## Decisions

### D1. Estructura del shell (patrón plataforma)
Header global (56px) con: toggle del panel · marca (link a home) · **búsqueda ⌘K** · utilidades (tema, notificaciones, perfil). **Panel izquierdo** de navegación (264px expandido / 72px colapsado) con ítems ícono+etiqueta. **Contenido** centrado a máx. 1280px. Referencia: Carbon UI shell + Atlassian.

### D2. Panel colapsable
Estado `colapsado` persistido en `localStorage` (`sayana.ui`). Escritorio: rail de 72px con tooltips; móvil (`<768px`): drawer superpuesto. El botón del header alterna el estado; en escritorio colapsa/expande y en móvil abre/cierra el drawer.

### D3. Tema claro/oscuro
- Tokens en `theme/tokens.css`: claro (marfil) y `[data-tema="oscuro"]` (carbón guinda) con paridad de superficies, textos y semánticos.
- Tema de PrimeReact: se sirve `lara-light-cyan` y `lara-dark-*` desde `public/themes/` y se conmuta el `<link id="tema-prime">` (PrimeReact 10 no expone `changeTheme`).
- Preferencia: `localStorage` (`sayana.tema`), inicial desde `prefers-color-scheme`; `data-tema` en `<html>`.

### D4. Conmutador: launcher + ⌘K
- **Launcher**: overlay con fichas por aplicación permitida (color + logo completo + badge), animado con Framer Motion, navegable por teclado; acento por app.
- **Command palette**: `cmdk` en un `Dialog` de PrimeReact; grupos (Aplicaciones, Navegación, Acciones), búsqueda difusa, recientes en `localStorage`, atajo ⌘K/Ctrl+K.

### D5. Perfil
Menú de usuario en el header (avatar con iniciales, nombre, rol) → página `/perfil` con pestañas: **Datos**, **Seguridad** (cambio de contraseña + sesiones), **Preferencias** (tema, notificaciones). Contratos:
```text
GET  /api/hub/profile            -> 200 | 401
PUT  /api/hub/profile            -> 200 | 400 | 409
PUT  /api/hub/profile/password   -> 204 | 400 | 401
GET  /api/hub/profile/sessions   -> 200 | 401
```

### D6. Identidad visual
Superficies marfil (`#FBF7F0`), tarjetas `surface-1` con hairline, dorado escaso, chacana/greca a baja opacidad, encabezados de módulo con el color contextual. Se aplica a topbar, sidebar, tarjetas y páginas existentes. Se retira la mención al contexto académico del footer.

### D7. Feedback y orientación
Toasts con PrimeReact para acciones, breadcrumb en el header, barra de progreso de ruta (componente propio) y estados vacíos/carga consistentes.

## Risks / Trade-offs

- [Tema oscuro sobre PrimeReact 10] → se conmuta el CSS del tema y se mantienen overrides propios; se valida con capturas en ambos temas.
- [Rediseño afecta tests E2E] → se actualizan `verify-5x` (conmutador) y `verify-8x` (nav) y se añade `verify-9x` para el shell.
- [cmdk + PrimeReact Dialog] → se usa el Dialog de PrimeReact como contenedor para mantener el estilo y la accesibilidad.

## Migration Plan

1. Tokens de tema + conmutador de tema. 2. Shell (header/panel/breadcrumbs). 3. Launcher + ⌘K. 4. Perfil (frontend + backend). 5. Identidad visual aplicada a páginas. 6. Verificación y evidencia.

## Open Questions

- ¿Iconografía adicional? Se mantiene PrimeIcons + SVG propios (chacana/greca) por consistencia.
