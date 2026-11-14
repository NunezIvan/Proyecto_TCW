---
version: alpha
name: SaYana-design-system
description: "Ecosistema digital UNMSM. Lenguaje de diseño andino-minimalista: superficies marfil cálidas, guinda #7A1C24 como color primario de marca, dorado #D49B35 como único acento escaso, y un color contextual por aplicación (Katu/Kipu/Kancha). La identidad andina (chacana y greca escalonada) aparece como profundidad decorativa de baja opacidad, nunca como ruido. Un solo acento cromático por superficie; en oscuro se usa una escalera de superficies grafito/azul noche con hairlines en lugar de sombras."

colors:
  # Marca
  guinda: "#7A1C24"
  guinda-hover: "#5E151B"
  guinda-focus: "#8F2530"
  dorado: "#D49B35"
  dorado-soft: "#E8B54A"
  # Acentos contextuales por aplicación
  katu: "#0D9F6E"
  kipu: "#1D70D6"
  kancha: "#4338CA"
  # Superficies (claro · marfil)
  canvas: "#FBF7F0"
  surface-1: "#FFFFFF"
  surface-2: "#F7F1E6"
  surface-3: "#F1E9DA"
  hairline: "#E7DFCF"
  hairline-strong: "#D8CDB6"
  # Superficies (oscuro · grafito/azul noche)
  canvas-night: "#0E141B"
  surface-night-1: "#161F2A"
  surface-night-2: "#1D2936"
  hairline-night: "#2C3B4B"
  # Texto
  ink: "#0F172A"
  ink-muted: "#475569"
  ink-subtle: "#7A8494"
  ink-night: "#EDF3F8"
  ink-night-muted: "#A9B8C8"
  # Semánticos
  success: "#0D9F6E"
  warning: "#D49B35"
  danger: "#B3261E"
  info: "#1D70D6"
  overlay: "#0E141B"

typography:
  display-lg:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 40px
    fontWeight: 600
    lineHeight: 1.12
    letterSpacing: -0.8px
  display-md:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 1.2
    letterSpacing: -0.4px
  heading:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: -0.2px
  body:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 1.55
    letterSpacing: 0
  body-sm:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 1.5
    letterSpacing: 0
  button:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 1.2
    letterSpacing: 0
  eyebrow:
    fontFamily: "Poppins, Arial, 'Times New Roman', sans-serif"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: 0.8px
  mono:
    fontFamily: "ui-monospace, Menlo, Monaco, Consolas, monospace"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 1.5
    letterSpacing: 0

rounded:
  xs: 4px
  sm: 8px
  md: 10px
  lg: 12px
  xl: 16px
  pill: 9999px

spacing:
  xxs: 4px
  xs: 8px
  sm: 12px
  md: 16px
  lg: 24px
  xl: 32px
  xxl: 48px
  section: 96px

components:
  button-primary:
    backgroundColor: "{colors.guinda}"
    textColor: "#FFFFFF"
    typography: "{typography.button}"
    rounded: "{rounded.sm}"
    padding: 10px 18px
  button-primary-hover:
    backgroundColor: "{colors.guinda-hover}"
  button-secondary:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    typography: "{typography.button}"
    rounded: "{rounded.sm}"
    padding: 10px 18px
  button-accent:
    backgroundColor: "{colors.dorado}"
    textColor: "#3A2005"
    typography: "{typography.button}"
    rounded: "{rounded.sm}"
  card:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    typography: "{typography.body}"
    rounded: "{rounded.lg}"
    padding: 24px
  card-module:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    rounded: "{rounded.lg}"
    border-top: "3px solid {colors.katu}"
  sidebar:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink-muted}"
    typography: "{typography.body-sm}"
  topbar:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    height: 56px
  input:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sm}"
    padding: 9px 12px
  badge-status:
    backgroundColor: "{colors.surface-2}"
    textColor: "{colors.ink-muted}"
    typography: "{typography.eyebrow}"
    rounded: "{rounded.pill}"
    padding: 2px 10px
  launcher-tile:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    rounded: "{rounded.lg}"
    padding: 16px
  command-palette:
    backgroundColor: "{colors.surface-1}"
    textColor: "{colors.ink}"
    rounded: "{rounded.lg}"
    padding: 8px
---

## Overview

SaYana es el ecosistema digital de la Universidad Nacional Mayor de San Marcos: un *hub* de identidad (SaYana) que integra tres aplicaciones — **Katu** (pagos), **Kipu** (trámites) y **Kancha** (espacios e incidencias). El lenguaje visual es **andino-minimalista**: superficies marfil cálidas, jerarquía por capas y hairlines, y la identidad inca (chacana y greca escalonada) como profundidad decorativa de baja opacidad.

El sistema toma tres decisiones estructurales de referentes de la industria:

- **Escalera de superficies + hairlines** en lugar de sombras (Linear): `canvas → surface-1 → surface-2 → surface-3`, con bordes de 1px. En modo oscuro la profundidad es exclusivamente por capas y hairlines, sin sombras.
- **Un solo acento cromático por superficie** (Supabase): en superficies de marca el acento escaso es el **dorado**; en el contexto de una aplicación, el acento es **el color de esa aplicación** (verde Katu, azul Kipu, índigo Kancha). Nunca dos acentos compitiendo.
- **Shell compartido Core → Platform → App** (Atlassian/Carbon): un header global (toggle del panel, marca, **breadcrumb jerárquico**, **“Vista para”**, utilidades), un **panel izquierdo** de navegación de producto y un **conmutador de aplicaciones** anclado a un ícono reservado a la derecha.

**Características clave**
- `ink` casi-negro (`#0F172A`), nunca negro puro; marfil `canvas` (`#FBF7F0`) en lugar de blanco puro.
- Guinda `#7A1C24` como color primario de marca; **dorado `#D49B35` escaso** (marca, focus, highlights), como el lavender de Linear.
- Colores contextuales por aplicación: `{colors.katu}` `{colors.kipu}` `{colors.kancha}`.
- Modo oscuro "grafito/azul noche": `{colors.canvas-night}` `#0E141B` — oscuro, sobrio y con acentos de marca legibles.
- Chacana y greca como **detalle decorativo** de opacidad 6–18%, jamás como fondo dominante.
- Profundidad por capas y hairlines; sombras sutiles solo en claro para tarjetas flotantes y mockups.

## Colors

### Marca
- **Guinda** (`{colors.guinda}`): color primario de marca. Botones primarios, marca, enlaces de énfasis, elementos activos del hub.
- **Guinda hover/focus** (`{colors.guinda-hover}`/`{colors.guinda-focus}`): estados del primario y anillo de foco.
- **Dorado** (`{colors.dorado}`): **acento escaso**. Marca, focus, subrayados y highlights. Nunca como fondo de sección.

### Acentos contextuales
- **Katu** (`{colors.katu}`), **Kipu** (`{colors.kipu}`), **Kancha** (`{colors.kancha}`): acento de la aplicación activa. Afecta encabezado de módulo, greca, tarjetas y elementos activos **solo dentro de esa aplicación**.

### Superficies (claro · marfil)
- **Canvas** (`{colors.canvas}`): fondo de página marfil cálido.
- **Surface 1** (`{colors.surface-1}`): tarjetas, paneles, header, sidebar.
- **Surface 2/3**: bandas alternas, cabeceras de tabla, superficies elevadas.
- **Hairline** (`{colors.hairline}`/`{colors.hairline-strong}`): bordes de 1px.

### Superficies (oscuro · grafito/azul noche)
- **Canvas night** (`{colors.canvas-night}` `#0E141B`), **surface night 1/2**, **hairline night**: escalera de profundidad oscura.

### Texto
- **Ink** (`{colors.ink}`): cuerpo y títulos. **Ink muted/subtle**: secundario/terciario.
- **Ink night** (`{colors.ink-night}`): texto sobre superficies oscuras.

### Semánticos
- **Success/Warning/Danger/Info**: estados. En modo claro usan fondos suaves; en oscuro usan fondos translúcidos y texto claro de alto contraste.

## Typography

- **Poppins** (fallback Arial → Times New Roman) para títulos y cuerpo. **Mono** del sistema para códigos (expediente `UNMSM-…`, FUT virtual, tickets).
- Display 500–600 con tracking negativo leve (−0.8px a 40px). El cuerpo se mantiene en 400.
- **Eyebrow** con tracking positivo (+0.8px) para etiquetas de sección.
- Jerarquía: `display-lg` 40 · `display-md` 28 · `heading` 20 · `body` 15 · `body-sm` 13 · `button` 14 · `eyebrow` 12.

## Layout

- Base 4px; tokens 4/8/12/16/24/32/48/96.
- **Shell**: header 56px; panel izquierdo 264px expandido / 72px colapsado (riel de íconos); contenedor de contenido máx. 1280px.
- Grillas de tarjetas 4-up → 2-up → 1-up; dashboards densos con KPIs + gráficos.
- El marfil es el espacio en blanco: las secciones se separan por capas (surface), no por grandes vacíos.

## Elevation & Depth

| Nivel | Tratamiento (claro) | Tratamiento (oscuro) | Uso |
|---|---|---|---|
| 0 | plano + hairline | plano + hairline | tarjetas base, filas |
| 1 | `0 1px 3px rgba(15,23,42,.06)` | sin sombra, `surface-night-1` | tarjetas, paneles |
| 2 | `0 8px 24px rgba(15,23,42,.08)` | `surface-night-2` | flotantes, mockups, launcher |
| 3 | `0 16px 48px rgba(15,23,42,.14)` | `surface-night-2` + hairline | modales, command palette |

**Profundidad decorativa**: chacanas (cruz escalonada) y grecas de baja opacidad; capturas reales del producto (mockups) como protagonistas. La **greca de meandro** (llave griega/inca) es la excepción estructural: rodea las tarjetas como marco continuo a color pleno.

## Shapes

Radios: `xs` 4 · `sm` 8 (botones/inputs) · `md` 10 · `lg` 12 (tarjetas) · `xl` 16 (modales/mockups) · `pill` 9999 (chips, badges, avatar). La placa de marca usa **marco dorado escalonado** (clip-path), único lugar con esquinas escalonadas.

## Components

- **Botones**: primario guinda (hover guinda-hover), secundario con hairline, acento dorado (escaso). Radios `sm` 8px.
- **Tarjetas**: `surface-1`, hairline; las de módulo llevan **marco de meandro** (`border.svg` vía `FrameBorder`, esquinas fijas y bordes repetidos con `round`, color de la app, 36px). En Katu la **tarjeta completa es clickeable** (sin link “Detalle”).
- **Detalle de servicio/pack (Katu)**: media 4:3 a la izquierda y ficha a la derecha (badges, **código copiable**, título con el acento del módulo, metadatos facultad/unidad, precio, **selector de cantidad** y acciones “Agregar al carrito” outlined + “Comprar ahora” primaria).
- **Sidebar**: ítems con ícono + etiqueta, activo con tinte del color contextual y barra lateral; cabeceras de sección en `eyebrow`.
- **Topbar**: toggle del panel · marca · **breadcrumb jerárquico** (`SaYana → sección → página`) · **“Vista para”** (modal compacto con el árbol de facultades) · utilidades (tema, notificaciones, perfil).
- **Header de módulo**: subheader pegado bajo el topbar (ancho del área de contenido) en las rutas de un módulo, con el **símbolo** del módulo + nombre, las **secciones centradas** (`Para ti · Trámites · Packs` en Katu) con **buscador inline animado** (botón circular que despliega el input), la **barra de filtros en una fila** (carrusel de categorías con flechas + “Ordenar por”, sin título), el **carrito como icono que abre un mini-carrito popover** y el **acento del módulo**; reutilizable por Kipu/Kancha.
- **Tarjetas de entrada**: los heroes de Katu comparten el **degradado verde** (solo las tarjetas de entrada, no las tarjetas de servicios/trámites); el hero de Kipu usa **degradado azul** con textos blancos y chip translúcido. La vista “Todas las facultades” se rotula explícitamente. En Inicio, Katu y Kipu se muestran como disponibles y solo Kancha queda como próximo.
- **Paginación**: componente común `‹ Página X de Y · N resultados ›` con el acento del subsistema (verde Katu, azul Kipu); Katu 9/página y Kipu 12/página (columnas masonry de 2, sin huecos verticales). Cada cambio de ruta reinicia el scroll para mostrar el encabezado y el enlace de volver.
- **Roles y ámbitos**: el rol se ejerce en una **facultad (ámbito)** que puede diferir de la adscripción; la “Vista para” se fija o limita a los ámbitos permitidos y las acciones (compra, administración, mantenimiento) se muestran u ocultan por la **capacidad efectiva**. Todos los roles pueden comprar en Katu para pruebas; el mantenimiento lo edita el ADMIN según su ámbito.
- **Kipu (trámites)**: catálogo con hero azul + filtros (búsqueda, tipo, pills de categoría), tarjetas horizontales en 2 columnas con disponibilidad, sin monto, y paginación azul (las **plantillas** se ofrecen en el detalle); detalle en dos columnas (DETALLE/CRONOGRAMA + requisitos/plantillas y enlace de pago a Katu sin precio); wizard de 3 pasos con stepper; solicitud con requisitos y **timeline**; bandeja de mesa de partes con paginación/búsqueda y **revisión documental por requisito** (Pendiente/Visto/Observado, revisor y fecha, vista previa y observación consolidada; aprobar solo con todos vistos); pago de la tasa vía Katu, documento final PDF con QR, notificaciones al staff y datos demo en todos los estados. **Expediente/FUT** con unidades por facultad, derivación/devolución, asignación, notas internas y SLA en días hábiles. **TUPA público**, versiones de documentos y exportación CSV. Acento azul.
- **Notificaciones**: historial en Cuenta con **icono por origen** (logo del subsistema o marca SaYana) y **modal de detalle** con filas según tipo/subsistema y acción a la entidad.
- **Controles**: altura estándar de **36 px** para botones, inputs, dropdowns, pills, tabs e iconos del shell.
- **Transición entre subsistemas**: barras horizontales contenidas en el **área de contenido** (`position: fixed` con `top/left` del área; cubren subheader y contenido, por encima de ellos); el topbar, el sidebar y el panel quedan visibles.
- **Kancha (espacios e incidencias)**: catálogo de espacios con capacidad, ubicación y tarifa; disponibilidad y validación de cruces; reservas con aprobación/rechazo/cancelación y timeline; incidencias con foto, prioridad, asignación y estados; SLA por prioridad. Acento índigo.
- **Mantenimiento global**: una sola opción en Administración abre la página con **selector de subsistema** (tarjetas con logo: Katu · Kipu · Kancha; los no implementados muestran “Próximamente”) y, para Katu, las secciones `Servicios · Packs · Categorías · Precios · Facultades` con tablas, diálogos de alta/edición y **carga de imagen con vista previa**; en solo lectura se ocultan las acciones. Sin FAB flotante.
- **Launcher de aplicaciones**: fichas por app (acento + badge) en el popover del panel; radio `lg`, sombra nivel 3.
- **Inputs**: `surface-1`, radio `sm`, foco con anillo del acento contextual.
- **Badges/chips**: `pill`, `eyebrow`.

## Do's and Don'ts

### Do
- Usar marfil `{colors.canvas}` como ancla; `{colors.ink}` nunca negro puro.
- Reservar el **dorado** para marca, focus y highlights; **un acento por superficie**.
- En modo oscuro, usar la **escalera de superficies + hairlines**, sin sombras.
- Aplicar el **color contextual** de la app solo dentro de su contexto.
- Chacana/greca a opacidad 6–18%, siempre decorativas.

### Don't
- No usar blanco puro ni negro puro.
- No introducir un segundo acento cromático en la misma superficie.
- No usar el dorado como fondo de sección ni en texto largo.
- No abusar de sombras en oscuro.
- No usar la greca como elemento estructural ni a alta opacidad (única excepción: el **marco de meandro** de las tarjetas, a color pleno).

## Responsive Behavior

| Nombre | Ancho | Cambios |
|---|---|---|
| Desktop | ≥1280px | panel expandido 264px, grillas 4-up |
| Laptop | 1024–1279px | panel expandido, grillas 3-up |
| Tablet | 768–1023px | panel colapsado (riel), grillas 2-up |
| Móvil | <768px | panel en drawer, 1-up, launcher a pantalla completa |

- Objetivos táctiles ≥44px en móvil; focus visible siempre (WCAG AA).
- El texto respeta contraste AA sobre marfil y sobre grafito/azul noche.

## Iteration Guide

1. Tocar un componente a la vez, referenciado por su token.
2. Decidir primero en qué superficie vive la sección.
3. Cuerpo por defecto en `{typography.body}` a 400.
4. Dorado y acentos: escasos. Un acento por superficie.
5. Mantener la paridad claro/oscuro: cada token de claro tiene su equivalente night.
6. Validar con capturas (claro y oscuro) antes de dar por cerrado.

## Known Gaps

- Fuente de marca propietaria: se usa **Poppins** como sustituto libre (jerarquía equivalente).
- El modo oscuro se implementa sobre el tema `lara-dark` de PrimeReact + overrides propios; algunos componentes de terceros pueden requerir ajuste puntual.
- Katu, Kipu y Kancha ya tienen sus flujos principales implementados; sus acentos contextuales y componentes comparten el mismo sistema de diseño.
