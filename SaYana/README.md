# Proyecto TCW — Grupo 4 · Ecosistema SaYana

Plataforma unificada de gestión y servicios de la Universidad Nacional Mayor de San Marcos: pagos, trámites, espacios e incidencias en un solo ecosistema, con identidad única para la comunidad sanmarquina y el público externo.

- **Curso:** Taller de Construcción de Software (TCW) — Ciclo 6
- **Grupo:** 4
- **Jira:** proyecto `G4TCW` (proyecto-tcw.atlassian.net)
- **Marca:** SaYana (San Marcos + *yanapay*, "ayudar"). Módulos: **Katu** (pagos), **Kipu** (trámites), **Kancha** (espacios e incidencias).
- **Cronograma (4 fases):** Fase I especificación y prototipo · **Fases II y III: MVP full-stack, API, DevOps, seguridad y despliegue (actual)** · Fase IV calidad, performance, observabilidad y release.

## Estructura del repositorio

```text
Proyecto_TCW/
  README.md       # índice general (este proyecto)
  SaYana/         # ecosistema completo
    README.md     # este documento
    frontend/     # Fase II: React + Vite + PrimeReact (landing, hub, identidad, admin)
    backend/      # Fase II: Spring Boot (monolito modular hub-identity, katu, kipu, kancha) + Flyway + MySQL
    infra/        # docker-compose.yml y dev.sh (arranque local sin Docker)
    openspec/     # flujo SDD: specs, changes activos y archivados
    assets/       # diagramas, mockups y evidencia (Fase I y Fase II)
    prototype/    # Fase I: prototipo funcional HTML/CSS/JS con API simulada
    informes/     # entregables de Fase I y Fase II + fuentes y scripts
    Logos/        # logos de marca (eKosystem, Katu, Kipu, Kancha)
```

## Stack

- **Frontend:** React 19 + Vite + PrimeReact (tema claro) + React Router + Framer Motion (transiciones entre aplicaciones).
- **Backend:** Spring Boot 3.5 por capas (controller → service → domain → repository), monolito modular (`hub-identity`, luego `katu`, `kipu`, `kancha`, `shared`), API REST, JWT + roles.
- **Base de datos:** MySQL 8.4 con migraciones Flyway versionadas y seeds.
- **Simulación interna:** validación local de documentos, pagos simulados y notificaciones internas; sin dependencias externas.
- **DevOps:** Docker Compose, Railway, Vercel y GitHub Actions.

## Inicio rápido (local, sin Docker)

Requisitos: Node 20+, JDK 21 y Maven. El entorno de desarrollo del grupo usa un toolchain portable en `~/.local/tools` (JDK, Maven y MySQL 8.4 sin instalación global); `SaYana/infra/dev.sh` lo aprovecha.

```bash
# Desde la raíz del repositorio (Proyecto_TCW/)
SaYana/infra/dev.sh db        # MySQL local (datos en ~/.local/tools/mysql-data)
SaYana/infra/dev.sh backend   # compila y levanta Spring Boot en :8080
SaYana/infra/dev.sh frontend  # levanta Vite en :5173
SaYana/infra/dev.sh all       # los tres

# Equivalente desde SaYana/
# infra/dev.sh all
```

- Frontend: http://localhost:5173 · API: http://localhost:8080 · Health: http://localhost:8080/actuator/health
- Las migraciones Flyway y los seeds corren automáticamente al arrancar el backend.

### Con Docker

```bash
cd SaYana/infra
cp .env.example .env
# Si el puerto 3306 ya está ocupado en el host:
# edita .env y usa SAYANA_DB_PORT=3307
docker compose up --build
```

Servicios: MySQL (`:3306` del contenedor; configurable con `SAYANA_DB_PORT`), backend (`:8080`) y frontend servido por Nginx (`:8081`). Verificado en este entorno con Docker Desktop: los tres contenedores quedan *healthy*, `GET /actuator/health` responde `UP` y el frontend carga el dashboard con datos reales.

## Usuarios de prueba (password `Sayana2026`)

| Correo | Rol y ámbito | Perfil | Uso |
|---|---|---|---|
| `admin@unmsm.edu.pe` | ADMINISTRADOR global | ADMINISTRATIVO | Todas las facultades: administración, dashboard y mantenimiento |
| `admin.fisi@unmsm.edu.pe` | ADMINISTRADOR en F0620 | ADMINISTRATIVO | Admin acotado (adscrito a F0601): usuarios y precios de FISI |
| `supervisor@unmsm.edu.pe` | SUPERVISOR en F0620 y F0601 | ADMINISTRATIVO | Dashboard y mantenimiento (solo lectura) en sus facultades |
| `tecnico@unmsm.edu.pe` | TECNICO en F0620 · SUPERVISOR en F0607 | ADMINISTRATIVO | Consulta Katu en F0620; en F0607 su vista sube a supervisor (adscrito a F0601) |
| `alumno@unmsm.edu.pe` | SOLICITANTE en F0620 | ESTUDIANTE | Compra en Katu y operaciones propias; vista fija |
| `empresa@proveedor.demo` | SOLICITANTE sin facultad | — | Persona jurídica, tarifa externa (RUC `20123456786`) |

Acceso: el login ofrece los tabs **Comunidad UNMSM** (correo `@unmsm.edu.pe`) y **Público externo**, ambos con correo y contraseña. Sin dependencias externas.

### Roles y ámbitos

- **Adscripción** (`usuario.unidep_codigo`): dato personal; **no** otorga permisos por sí solo.
- **Ámbito de función** (`usuario_facultad_rol`): facultad donde se ejerce el rol. Puede ser **distinta de la adscripción** (p. ej. técnico adscrito a F0601 con rol en F0620).
- **Vista para**: SOLICITANTE fija a su facultad; TECNICO/SUPERVISOR y ADMIN acotado solo entre sus ámbitos (selector si tiene más de uno); ADMIN global todas. Un valor persistido no permitido se corrige al ámbito permitido.
- Roles efectivos = globales ∪ rol(es) de la facultad seleccionada; el backend valida siempre la facultad y resuelve los permisos contra la base de datos.

| Capacidad | SOLICITANTE | TECNICO | SUPERVISOR | ADMIN acotado | ADMIN global |
|---|---|---|---|---|---|
| Ver los 4 sistemas | ✓ | ✓ | ✓ | ✓ | ✓ |
| Katu: comprar | ✓ | ✓ (prueba) | ✓ (prueba) | ✓ (prueba) | ✓ (prueba) |
| Katu: mantenimiento | — | — | lectura | lectura + precios de su fac. | todo |
| Usuarios | — | — | — | su facultad | todos |
| Dashboard | — | — | su facultad | su facultad | global |
| Configuración global | — | — | — | — | ✓ |

## API del hub (Fase II)

| Método y ruta | Descripción |
|---|---|
| `POST /api/hub/auth/register/natural` | Registro de persona natural con validación local de DNI |
| `POST /api/hub/auth/register/legal` | Registro de persona jurídica con validación local de RUC |
| `POST /api/hub/auth/login` | Login por correo y contraseña para ambos tabs (JWT) |
| `GET /api/hub/auth/me` | Perfil del usuario autenticado |
| `GET /api/hub/notifications` · `POST /{id}/read` · `POST /simular-evento` | Bandeja, contador y evento simulado |
| `GET /api/hub/wallet` · `GET /{id}/descargar` | Comprobantes y descarga |
| `GET /api/resenas` · `POST /api/resenas` | Resumen y registro de reseñas de Kipu/Kancha |
| `GET /api/resenas/bandeja` | Bandeja consolidada de reseñas para staff |
| `CRUD /api/hub/admin/users` · `PATCH /{id}/estado` | Usuarios (ADMIN global o acotado a su facultad) |
| `CRUD /api/hub/admin/catalogs/{tipo-documento\|rol\|parametro}` | Catálogos con regla de no eliminación en uso |
| `GET /api/hub/dashboard/summary?desde&hasta&facultad` | Indicadores (SUPERVISOR/ADMIN; filtrados por facultad) |
| `GET /api/hub/dashboard/analytics?desde&hasta&facultad` | Analítica por subsistema para el dashboard |
| `GET /api/hub/admin/roles/matriz` | Matriz de capacidades por rol (ADMIN global) |

Errores uniformes: `{ "error": { "code", "message", "details" } }`.

## Aseguramiento de calidad

El alcance de Fases II y III no incluye un informe de pruebas automatizadas. Se aplican validaciones de DTO, reglas de negocio, autorización en backend y revisión manual de los flujos principales.

## Evidencia Fase II

| Landing | Acceso dual | Hub + switcher |
|---|---|---|
| ![Landing](assets/evidence/fase2/01-landing-publica.png) | ![Acceso](assets/evidence/fase2/03-acceso-dual.png) | ![Hub](assets/evidence/fase2/05-hub-administrador.png) |
| Transición a Kancha | Notificaciones | Mis comprobantes |
| ![Transición](assets/evidence/fase2/07-transicion-kancha.png) | ![Notificaciones](assets/evidence/fase2/12-notificaciones.png) | ![Mis comprobantes](assets/evidence/fase2/13-wallet-comprobantes.png) |
| Alta duplicada (409) | Catálogo en uso | Dashboard |
| ![409](assets/evidence/fase2/09-admin-usuarios-409.png) | ![Catálogo](assets/evidence/fase2/10-catalogos-en-uso.png) | ![Dashboard](assets/evidence/fase2/11-dashboard-indicadores.png) |

Las capturas del flujo end-to-end, de las páginas, del shell, del perfil y de la administración están en `assets/evidence/fase2/`.

## Shell e identidad

El área autenticada sigue el lenguaje de diseño de **[`DESIGN.md`](DESIGN.md)** (formato DESIGN.md): superficies marfil, guinda y dorado escaso, chacana/greca como detalle, y un acento por aplicación.

- **Header global**: toggle del panel, marca, **breadcrumb jerárquico** (`SaYana → sección → página`), **“Vista para: [facultad]”** (etiqueta fija para el SOLICITANTE; modal compacto con el árbol solo para quien tiene varios ámbitos o es ADMIN global), notificaciones, cambio de tema y menú de usuario. Los controles del shell comparten una **altura estándar de 36 px**.
- **Panel colapsable**: riel de íconos en escritorio (con persistencia) y drawer en móvil.
- **Navegación**: cada cambio de ruta (p. ej., abrir un servicio o trámite) reinicia el scroll al inicio, de modo que siempre se ve el encabezado y el enlace **“Volver al catálogo”**.
- **Orden del panel**: **Inicio** primero (sin cabecera "HUB"), **Aplicaciones** (Katu · Kipu · Kancha, visibles para todos los roles), **Cuenta** (**Mi cuenta** y **Mis comprobantes**) y **Administración** (según capacidad: Usuarios, Tipos de documento, Roles, Facultades, Dashboard y Mantenimiento).
- **Modo oscuro suave** "grafito/azul noche": superficies oscuras, acentos de marca y estados semánticos con contraste legible.
- **Cambio de aplicación desde el panel**: cada aplicación con su símbolo y un popover (logo completo + descripción) al pasar el cursor; al **cambiar de subsistema** se reproduce una **transición de barras horizontales** (dos tonos del color destino, sin logos) **contenida en el área de contenido**: cubre el subheader y el contenido (por encima de ellos), dejando visibles el panel, el topbar y el sidebar.
- **Notificaciones en popup**: la campana abre un panel debajo del icono (la campana alterna; un click dentro no lo cierra; se cierra al hacer click fuera o `Escape`), con contador, "marcar leída", **borrado individual** y **Limpiar todo**.
- **Marco de greca**: las tarjetas del ecosistema llevan un **marco de meandro** (`public/brand/border.svg`) en los cuatro lados, con el **color del subsistema**, aplicado por `FrameBorder` (modo overlay, esquinas fijas y bordes repetidos con `round`); grosor 13px (8px en el popover del menú). Los divisores bajo títulos usan el meandro continuo (`GrecaDivider`).
- **Inicio**: **banner grande** de novedades y avisos (imagen con overlay + texto y CTA dentro) + **acciones rápidas** por subsistema. **Katu, Kipu y Kancha aparecen como disponibles** y el ecosistema muestra su estado real.
- **Cuenta** (panel): **Mi cuenta** y **Mis comprobantes**; dentro de Mi cuenta, las pestañas **Datos · Seguridad · Preferencias** son la sub-navegación.
- **Perfil**: vista completa (documento, datos personales, contacto y ubicación) con botón **Editar perfil**; el formulario permite editar los datos personales, de contacto y de ubicación (documento y correo institucional de solo lectura).
- **Seguridad**: **cambio de contraseña** (actual + nueva + confirmación, mínimo 8 caracteres) y **dispositivos y sesiones** (SO, navegador, tipo, ubicación/IP, última actividad y "Este dispositivo") con **cerrar sesión** y **cerrar todas las demás**.
- **Mis comprobantes**: solo boletas y facturas emitidas por **Katu**, con **vista previa del PDF** (visor nativo) y **descarga**. Kipu y Kancha no generan comprobantes: son módulos de trámites y espacios.
- **Administración**: **Usuarios**, **Tipos de documento** (fijos: DNI, RUC, CE, PAS, solo lectura), **Roles** (catálogo + **matriz de capacidades** por rol y ámbito) y **Dashboard**. La asignación de roles se realiza en Usuarios.
- **Mantenimiento global**: una sola opción **Mantenimiento** en Administración que abre una página con **selector de subsistema** (tarjetas con logo: Katu · Kipu · Kancha; los no implementados muestran “Próximamente”). Sin FAB ni drawer flotante. El ADMIN edita (el acotado, los precios de su facultad); el SUPERVISOR y el técnico con rol de supervisor lo leen. La rueda sobre las tablas desplaza la página.

| Shell (claro) | Shell (oscuro) |
|---|---|
| ![Shell claro](assets/evidence/fase2/20-shell-claro.png) | ![Shell oscuro](assets/evidence/fase2/21-shell-oscuro.png) |
| Menú de aplicaciones (hover) | Vista para (modal) |
| ![Menú](assets/evidence/fase2/22-menu-aplicaciones.png) | ![Vista](assets/evidence/fase2/61-vista-modal.png) |
| Inicio con anuncios y acciones | Notificaciones en popup |
| ![Inicio](assets/evidence/fase2/25-home-anuncios.png) | ![Notificaciones](assets/evidence/fase2/26-notificaciones-popup.png) |
| Hover de aplicación | Transición entre aplicaciones |
| ![Hover](assets/evidence/fase2/27-hover-aplicacion.png) | ![Transición](assets/evidence/fase2/28-transicion.png) |
| Perfil (vista) | Perfil (edición) |
| ![Perfil](assets/evidence/fase2/29-perfil-vista.png) | ![Editar](assets/evidence/fase2/30-perfil-editar.png) |
| Seguridad: dispositivos y sesiones | Tipos de documento |
| ![Seguridad](assets/evidence/fase2/31-perfil-seguridad.png) | ![Tipos](assets/evidence/fase2/32-admin-tipos-documento.png) |
| Roles | Marco de greca |
| ![Roles](assets/evidence/fase2/33-admin-roles.png) | ![Marco](assets/evidence/fase2/34-marco-greca.png) |
| Modo oscuro | Matriz de roles y capacidades |
| ![Oscuro](assets/evidence/fase2/35-modo-oscuro.png) | ![Matriz](assets/evidence/fase2/123-roles-matriz.png) |
| Mis comprobantes Katu | Solicitud Kipu impaga (staff, solo lectura) |
| ![Wallet](assets/evidence/fase2/127-wallet-katu.png) | ![Kipu impaga](assets/evidence/fase2/126-kipu-solicitud-impaga-staff.png) |
| Perfil sin marco | |
| ![Perfil sin marco](assets/evidence/fase2/46-perfil-sin-marco.png) | |
| Panel (Inicio · Aplicaciones · Cuenta) | Wallet con descarga PDF |
| ![Panel](assets/evidence/fase2/57-sidebar.png) | ![Wallet](assets/evidence/fase2/56-wallet-descarga.png) |

## Katu (pagos y comercio)

Primera versión funcional inspirada en San Market, con **header propio del módulo**: **símbolo** de Katu + nombre, las secciones centradas (`Para ti · Trámites · Packs`) con un **buscador que se despliega con animación dentro del mismo wrap** (botón circular de lupa; aplica a las tres secciones), una **barra de filtros en una fila** con **carrusel de categorías** (flechas solo si desborda) y “Ordenar por” (sin título) y el **carrito como icono con badge** (popover) a la derecha.

- **Para ti** (portada personalizada): saludo con la facultad visible (con la vista **“Todas las facultades”** muestra ese texto y el catálogo general con precio base), **recomendados con el precio de tu facultad** (`katu_precio`), **los más pedidos** (compras pagadas), **packs** y **resultados de búsqueda**; sin catálogo completo (se retiró “Explora el catálogo”).
- **Servicios y packs**: **precio por perfil (interno/externo) y por facultad** (FISI con overrides) e **imagen real por categoría** (fotos CC recortadas a 1200×675, **representativas y del contexto estudiantil** —estudiantes, docentes y personal administrativo; sin dibujos ni escaneos literales: constancias/certificados/grados = estudiantes, matrícula = registro, cursos = estudiantes en clase, otros = personal administrativo—), con créditos en `public/brand/katu/CREDITS.md` y el override del administrador.
- **Trámites** (servicios tipo `TRAMITE` que habilitan un trámite en Kipu) y **Packs** (combos con precio especial); las **pills de categoría** filtran Para ti y Trámites, y **Ordenar por** aplica a las tres secciones.
- **Detalle de servicio y pack**: la **tarjeta completa es clickeable** (sin botón “Detalle”) y abre una vista con **imagen 4:3**, badges, **código copiable**, título en el acento del módulo, **facultad/unidad** (y lista “Incluye” en packs), precio (referencial tachado en packs), **selector de cantidad (máx. 200)** y las acciones **“Agregar al carrito”** y **“Comprar ahora”**.
- **Tarjetas de entrada**: todos los heroes del módulo (Para ti, Trámites, Packs, Carrito, Ticket y Mis compras) usan el **degradado verde Katu**; las tarjetas de servicios/trámites conservan su superficie neutra.
- **Paginación**: `‹ Página X de Y · N resultados ›` con 9 ítems por página y acento verde.
- **Roles en Katu**: **todos los roles pueden comprar/solicitar** (modo prueba del sistema); el mantenimiento lo edita el ADMIN (global o acotado para los precios de su facultad) y el SUPERVISOR lo lee.
- **Mantenimiento global** (Administración → selector de subsistema → Katu): tabs **Servicios · Packs · Categorías · Precios por facultad · Facultades** con alta/edición, activar/desactivar, eliminación y **subida/cambio de imagen** (JPG/PNG/WebP, máx. 2 MB). El **ADMINISTRADOR** edita; el **SUPERVISOR** solo consulta.
- **Carrito** persistente; el icono abre un **mini-carrito** (popover que aparece al pasar el cursor, **se mantiene abierto al entrar al panel** y se fija con click) con ítems, total, “Mis compras” y “Ver carrito”, sin “Seguir comprando”.
- **Ticket de pago** (`P#####-##`, vigencia 24 h) con **boleta** (DNI) o **factura** (RUC + razón social).
- **Pago simulado**: Yape, Plin o tarjeta como etiquetas visuales; no hay pasarela externa.
- **Comprobante** con el modelo del PDF de la UNMSM (RUC 20148092282, cliente, ítems, QR, totales y monto en letras), con el **logo del subsistema** en la cabecera, su etiqueta de color y **marca de agua**; disponible como **PDF real**, **con vista previa** y **descargable desde Mis comprobantes**.
- **Integración**: al pagar se registra una notificación y el comprobante aparece en el hub.

| Para ti | Carrito |
|---|---|
| ![Para ti](assets/evidence/fase2/48-katu-catalogo.png) | ![Carrito Katu](assets/evidence/fase2/49-katu-carrito.png) |
| Ticket de pago | Comprobante (modelo PDF) |
| ![Ticket Katu](assets/evidence/fase2/50-katu-ticket.png) | ![Comprobante Katu](assets/evidence/fase2/51-katu-comprobante.png) |
| Métodos de pago | Catálogo (tema oscuro) |
| ![Pagos Katu](assets/evidence/fase2/52-katu-pagos.png) | ![Katu oscuro](assets/evidence/fase2/53-katu-oscuro.png) |
| Vista móvil | |
| ![Katu móvil](assets/evidence/fase2/54-katu-movil.png) | |
| Comprobante con logo y marca de agua | |
| ![Comprobante con logo](assets/evidence/fase2/55-comprobante-logo.png) | |
| Mantenimiento global | Servicio con imagen |
| ![Mantenimiento](assets/evidence/fase2/58-admin-katu.png) | ![Imagen](assets/evidence/fase2/59-catalogo-imagen.png) |
| Para ti (buscador en el nav) | Vista para (modal) |
| ![Para ti vista](assets/evidence/fase2/60-para-ti-vista.png) | ![Vista](assets/evidence/fase2/61-vista-modal.png) |
| Mantenimiento global (selector) | Supervisor (solo lectura) |
| ![Mantenimiento global](assets/evidence/fase2/62-mantenimiento-global.png) | ![Supervisor](assets/evidence/fase2/63-mantenimiento-supervisor.png) |
| Cards con imagen real | Mini-carrito (popover) |
| ![Imágenes](assets/evidence/fase2/64-katu-imagenes.png) | ![Mini-carrito](assets/evidence/fase2/65-mini-carrito.png) |
| Filtros de Trámites | Vista previa del comprobante |
| ![Filtros](assets/evidence/fase2/66-tramites-filtros.png) | ![Preview](assets/evidence/fase2/67-preview-comprobante.png) |
| Vista previa del comprobante Katu | |
| ![Preview Katu](assets/evidence/fase2/68-preview-katu.png) | |
| Detalle de servicio | Detalle de pack |
| ![Detalle](assets/evidence/fase2/69-detalle-servicio.png) | ![Detalle pack](assets/evidence/fase2/70-detalle-pack.png) |
| Técnico con compra habilitada | Técnico como supervisor (F0607) |
| ![Técnico](assets/evidence/fase2/71-tecnico-consulta.png) | ![Técnico supervisor](assets/evidence/fase2/72-tecnico-supervisor.png) |
| Admin acotado (usuarios de su facultad) | Empresa sin facultad |
| ![Admin acotado](assets/evidence/fase2/73-admin-acotado.png) | ![Empresa](assets/evidence/fase2/74-empresa-sin-facultad.png) |

## Kipu (trámites)

Módulo de atención de trámites inspirado en el MAT de la UNMSM, adaptado al diseño SaYana (acento azul).

- **Catálogo** (`/kipu`): hero azul en degradado, trámites de la facultad visible en **tarjetas horizontales en columnas masonry de 2** (sin huecos verticales), con categorías, tipo TUPA/No TUPA, búsqueda y chip de disponibilidad (sin mostrar el monto), **paginación de 12 por página** en azul e ícono centrado verticalmente. Las **plantillas de documentos** se muestran solo al abrir el detalle.
- **Detalle** (`/kipu/tramites/:id`): tarjetas DETALLE y CRONOGRAMA, requisitos, **sección “Plantillas de documentos”** descargables y **enlace “Pagar en Katu”** al servicio asociado (sin indicar el precio).
- **Solicitud**: wizard de 3 pasos (datos del remitente → requisitos con **archivo real** PDF/JPG/PNG ≤2 MB → resumen), con **seguimiento en timeline**.
- **Mis trámites** (`/kipu/mis-tramites`): Mis Solicitudes y Expedientes; el solicitante corrige cuando está OBSERVADO.
- **Mesa de partes** (`/kipu/bandeja`, TECNICO/SUPERVISOR): solo aparecen solicitudes con la tasa pagada o que no la requieren; se revisan **Aprobar / Observar / Rechazar**, con evento del timeline y **notificación KIPU**.
- **Mantenimiento de Kipu** (`/admin/mantenimiento` → Kipu): **Trámites**, **Requisitos y plantillas**, **Pagos**, y **Unidades y rutas** (dependencias, personal asignado y ruta por trámite). Los trámites permiten configurar **documento resultante requerido** y su nombre. El ADMIN global edita todo; el ADMIN acotado, los trámites de su facultad; el SUPERVISOR lee.
- **Estados**: `REGISTRADO → OBSERVADO/CORREGIDO → APROBADO/RECHAZADO`.
- **Expediente y FUT**: dependencias por facultad (**Mesa de Partes → Grados → Decanato**), ruta configurable por trámite, derivación/devolución, asignación y notas internas. El solicitante ve la traza pública y la unidad actual.
- **SLA**: plazo por paso en días hábiles (feriados configurables), fecha límite, semáforo y alertas al responsable/supervisor.
- **Bandeja por unidad**: selector de unidad, paginación de 10, búsqueda por código/asunto/trámite, filtros por estado, observaciones y asignación (**Disponibles / Mis asignadas / Todas**). El botón **Tomar** es una asignación manual; el técnico revisa, el supervisor/admin asigna y deriva.
- **Dashboard**: indicadores de solicitudes Kipu (pendientes, observadas, aprobadas, rechazadas, tiempo medio y satisfacción).
- **Pago de la tasa**: la solicitud genera una **orden en Katu** con referencia, muestra el estado **Pendiente/Pagado**, regenera la orden si vence, vuelve a Kipu tras pagar y bloquea la aprobación hasta confirmar el pago. Al generar la solicitud desde el wizard, si el trámite tiene tasa se crea la orden y se abre **directamente Katu** para pagar; el detalle incluye **“Ver ticket”** con icono para consultar la orden en cualquier estado. El pago tiene **30 días de vigencia**; al aprobar queda **Usado** y no se reutiliza. Un rechazo o vencimiento deja **Reembolso pendiente**, que el administrador registra en la pestaña **Pagos**; el ticket de Katu se muestra en modo lectura y **no permite volver a pagar**. La confirmación enlaza el comprobante, el timeline y las notificaciones.
- **Documento final**: al aprobar se emite una **constancia PDF con QR y código de verificación**, descargable desde la solicitud y verificable en la **página pública** `/kipu/verificar/:codigo` sin iniciar sesión.
- **Reseñas**: al cerrar una solicitud, solo el solicitante puede calificar de 1 a 5 estrellas con comentario; el staff puede leerlas en modo solo lectura y en la pestaña **Reseñas** de la bandeja. La validación de autoría y estado terminal se aplica en backend.
- **Documentos resultantes**: algunos trámites pueden configurarse como **“Requiere documento resultante”** (por ejemplo, **Carta de presentación** en `CAR-PRE` y `CAR-PRAC`). El staff autorizado adjunta uno o varios PDF/JPG/PNG ≤2 MB desde el detalle de la solicitud; si el trámite lo exige, la aprobación queda bloqueada hasta cargarlo. El solicitante los descarga cuando la solicitud está **APROBADA/ATENDIDA** y cada carga/eliminación deja evento y notificación.
- **TUPA público** (`/kipu/tupa`): catálogo abierto por facultad, búsqueda, requisitos, cronograma y plantillas descargables sin sesión.
- **Versiones de documentos**: cada reemplazo conserva el historial descargable del requisito.
- **Reportes**: exportación CSV de las solicitudes visibles para la bandeja.
- **Requisitos condicionales**: cada requisito puede limitarse a un perfil institucional (estudiante, docente, investigador o administrativo) y se omite en la solicitud cuando no aplica.
- **Endurecimiento de archivos**: validación de firma PDF/JPG/PNG además de MIME y tamaño; **enlace “Saltar al contenido”** para accesibilidad.
- **Notificaciones al staff**: la mesa de partes recibe aviso cuando una solicitud sin tasa se registra, cuando se confirma el pago de una tasa o cuando el solicitante corrige; las solicitudes impagas no entran a la cola operativa. Cada notificación deja un **correo simulado en outbox**.
- **Revisión documental por requisito** (mesa de partes): cada documento se marca **Pendiente / Visto / Observado**, con **revisor y fecha**, **vista previa** de PDF/imágenes y **observación por documento**. La solicitud solo se **aprueba** si todos los documentos están vistos; para **observar** se exige al menos un documento observado y el resumen se consolida automáticamente. Si la solicitud no tiene adjuntos, puede observarse o rechazarse con el texto/motivo; **Visto** sigue exigiendo archivo. La corrección queda bloqueada hasta reemplazar los documentos observados. La bandeja muestra el avance (`x/y vistos · obs.`) y permite filtrar **Con observaciones**.
- **Catálogo ampliado**: 48 ítems en Katu (46 trámites y 2 servicios) y 46 trámites Kipu (datos tipo San Market/MAT, migración V18); revisión documental en V20/V21.
- **Plantillas y demo**: 10 trámites con formato PDF descargable (generado de forma idempotente) y 8 solicitudes de ejemplo en REGISTRADO, OBSERVADO, CORREGIDO, APROBADO y RECHAZADO con requisitos, archivos y timeline (migración V19).

| Catálogo | Detalle con tasa Katu |
|---|---|
| ![Catálogo Kipu](assets/evidence/fase2/75-kipu-catalogo.png) | ![Detalle](assets/evidence/fase2/76-kipu-tramite.png) |
| Wizard de solicitud | Solicitud con seguimiento |
| ![Wizard](assets/evidence/fase2/77-kipu-wizard.png) | ![Solicitud](assets/evidence/fase2/78-kipu-solicitud.png) |
| Bandeja del técnico | Revisión aprobada |
| ![Bandeja](assets/evidence/fase2/79-kipu-bandeja.png) | ![Revisión](assets/evidence/fase2/80-kipu-revision.png) |

API: `GET /api/kipu/categorias` · `GET /api/kipu/tramites[/{id}]` · `GET /api/kipu/tramites/{id}/plantillas/{pid}/archivo` · `GET|POST /api/kipu/solicitudes[/{id}]` · `POST /api/kipu/solicitudes/{id}/requisitos/{rid}/archivo` · `POST /api/kipu/solicitudes/{id}/documentos-resultado` · `DELETE /api/kipu/solicitudes/{id}/documentos-resultado/{documentoId}` · `GET /api/kipu/solicitudes/{id}/documentos-resultado/{documentoId}/archivo` · `POST /api/kipu/solicitudes/{id}/corregir` · `PATCH /api/kipu/solicitudes/{id}/estado` · `GET /api/kipu/bandeja` · `GET|POST|PUT|PATCH|DELETE /api/kipu/admin/…`.

## Kancha (espacios e incidencias)

Primera versión funcional del módulo de espacios: reservas de aulas, laboratorios, auditorios y recintos deportivos, más reporte y atención de incidencias.

- **Espacios**: catálogo por facultad con ubicación, capacidad, tarifa por hora, disponibilidad y bloqueos.
- **Reservas**: solicitud con fecha/hora y motivo, validación de cruces, aprobación/rechazo por supervisor o admin, cancelación y timeline.
- **Incidencias**: reporte con categoría, prioridad, descripción, ubicación y foto; asignación a técnico, estados `REPORTADO → ASIGNADO → EN_ATENCION → RESUELTO → CERRADO`, SLA por prioridad y timeline.
- **Detalle de reserva** (`/kancha/reservas/:id`) y **detalle de incidencia** (`/kancha/incidencias/:id`): página completa con datos del espacio/ubicación, solicitante, estado, SLA, foto, timeline y panel lateral de contexto.
- **Bandeja**: cada fila abre el detalle completo; incluye búsqueda, filtros por estado y paginación. Técnico atiende incidencias; supervisor/admin aprueba reservas, asigna y cierra.
- **Mantenimiento Kancha**: espacios y categorías de incidencia (ADMIN global o acotado).
- **Inicio**: Kancha disponible en el hub, con acciones rápidas y color índigo.
- **Reseñas**: al finalizar una reserva o incidencia, el solicitante puede calificar de 1 a 5 estrellas; el staff accede a la pestaña **Reseñas** de la bandeja en modo lectura.

| Inicio Kancha | Reserva creada |
|---|---|
| ![Kancha inicio](assets/evidence/fase2/114-kancha-inicio.png) | ![Reserva](assets/evidence/fase2/115-kancha-reserva.png) |
| Incidencia reportada | Bandeja de atención |
| ![Incidencia](assets/evidence/fase2/116-kancha-incidencia.png) | ![Bandeja](assets/evidence/fase2/117-kancha-bandeja.png) |
| Mantenimiento Kancha | Detalle de reserva |
| ![Mantenimiento](assets/evidence/fase2/118-kancha-mantenimiento.png) | ![Detalle reserva](assets/evidence/fase2/124-kancha-preview-reserva.png) |
| Detalle de incidencia | |
| ![Detalle incidencia](assets/evidence/fase2/125-kancha-preview-incidencia.png) | |

## Dashboard analítico

Dashboard del hub con datos reales y secciones por subsistema (Resumen, Katu, Kipu y Kancha), filtro por rango de fechas y por facultad según la vista activa.

- **Resumen**: usuarios, sesiones, notificaciones, ingresos, solicitudes Kipu y actividad Kancha.
- **Katu**: órdenes, ingresos, ticket promedio, tasa de pago, estados, métodos de pago, servicios más vendidos e ingresos por día.
- **Kipu**: solicitudes, aprobadas, observadas, vencidas, SLA, tiempo de atención, estados y trámites más solicitados.
- **Kancha**: reservas, incidencias abiertas/resueltas, ocupación estimada, SLA, horas reservadas, ingresos, estados, espacios y categorías.
- **Satisfacción**: KPI de reseñas y distribución de 1–5 estrellas por módulo, con filtros de fecha y facultad.
- **Gráficos**: series temporales, barras de ranking y donas de distribución construidas con SVG/CSS, sin dependencias adicionales.
- API: `GET /api/hub/dashboard/analytics?desde&hasta&facultad`.

| Resumen | Katu |
|---|---|
| ![Dashboard resumen](assets/evidence/fase2/119-dashboard-resumen.png) | ![Dashboard Katu](assets/evidence/fase2/120-dashboard-katu.png) |
| Kipu | Kancha |
| ![Dashboard Kipu](assets/evidence/fase2/121-dashboard-kipu.png) | ![Dashboard Kancha](assets/evidence/fase2/122-dashboard-kancha.png) |

## Notificaciones

- **Historial de notificaciones** en **Cuenta** (`/notificaciones`): filtros por origen/estado, búsqueda, marca de no leída y **“Ver detalle”**.
- **Icono por origen**: logo del subsistema con su color (Katu/Kipu/Kancha) o marca SaYana para las generales.
- **Modal de detalle**: información base + filas según el tipo/subsistema (comprobante o solicitud) y acción **“Ir al comprobante / Ir a la solicitud”**. El popover de la campana conserva el listado rápido y enlaza al historial.

| Historial | Detalle |
|---|---|
| ![Historial](assets/evidence/fase2/81-notificaciones-historial.png) | ![Detalle](assets/evidence/fase2/82-notificacion-detalle.png) |
| Kipu con vista "Todas" (ADMIN) | Filtro por origen |
| ![Kipu Todas](assets/evidence/fase2/83-kipu-todas-admin.png) | ![Filtro](assets/evidence/fase2/84-notificaciones-filtro.png) |
| Usuarios · ámbitos sin desbordar | Catálogo Katu ampliado (pagina) |
| ![Usuarios](assets/evidence/fase2/85-usuarios-modal-ambitos.png) | ![Katu](assets/evidence/fase2/86-katu-catalogo-ampliado.png) |
| Mantenimiento de Kipu | |
| ![Mantenimiento Kipu](assets/evidence/fase2/87-mantenimiento-kipu.png) | |
| Hero Katu en verde ("Todas las facultades") | Paginación Katu |
| ![Hero Katu](assets/evidence/fase2/88-katu-hero-verde.png) | ![Paginación Katu](assets/evidence/fase2/89-katu-paginador-verde.png) |
| Hero Kipu en azul | Paginación Kipu |
| ![Hero Kipu](assets/evidence/fase2/90-kipu-hero-azul.png) | ![Paginación Kipu](assets/evidence/fase2/91-kipu-paginador-azul.png) |
| Solicitudes demo con estados | Detalle con scroll reiniciado |
| ![Estados](assets/evidence/fase2/93-kipu-mis-tramites-estados.png) | ![Scroll](assets/evidence/fase2/95-kipu-detalle-scroll.png) |
| Vista previa del documento | Aprobación bloqueada |
| ![Preview](assets/evidence/fase2/96-kipu-preview-documento.png) | ![Bloqueo](assets/evidence/fase2/97-kipu-aprobacion-bloqueada.png) |
| Observación consolidada | Detalle observado (solicitante) |
| ![Consolidada](assets/evidence/fase2/98-kipu-observacion-consolidada.png) | ![Observado](assets/evidence/fase2/99-kipu-solicitud-observada.png) |
| Aprobación final | Bandeja con avance documental |
| ![Aprobación](assets/evidence/fase2/100-kipu-aprobacion-final.png) | ![Bandeja](assets/evidence/fase2/101-kipu-bandeja-progreso.png) |
| Observar un documento | Documento final emitido |
| ![Observar](assets/evidence/fase2/102-kipu-observar-documento.png) | ![Documento](assets/evidence/fase2/103-kipu-documento-emitido.png) |
| Pago de tasa confirmado | Ticket de pago desde Kipu |
| ![Pago](assets/evidence/fase2/104-kipu-pago-confirmado.png) | ![Ticket](assets/evidence/fase2/105-katu-pago-kipu.png) |
| Verificación pública del documento | Pagos de trámites (admin) |
| ![Verificación](assets/evidence/fase2/106-kipu-verificacion.png) | ![Pagos](assets/evidence/fase2/107-kipu-pagos-admin.png) |
| Expediente en Mesa de Partes | Derivación a Grados |
| ![Mesa de Partes](assets/evidence/fase2/108-expediente-mesa-partes.png) | ![Derivar](assets/evidence/fase2/109-expediente-derivar.png) |
| Traza pública del solicitante | Unidades y rutas (admin) |
| ![Traza](assets/evidence/fase2/110-expediente-solicitante.png) | ![Unidades](assets/evidence/fase2/111-kipu-unidades-rutas.png) |
| TUPA público | Ticket en reembolso (solo lectura) |
| ![TUPA](assets/evidence/fase2/112-tupa-publico.png) | ![Reembolso](assets/evidence/fase2/113-ticket-reembolso.png) |

## Administración: Facultades

La página **`/admin/facultades`** concentra el CRUD de facultades y dependencias (solo ADMIN global), fuera del mantenimiento de los subsistemas.

API: `GET /api/hub/facultades` · `GET|POST|PUT|DELETE /api/hub/admin/facultades` · `GET /api/katu/para-ti` · `GET /api/katu/categorias` · `GET /api/katu/catalogo` · `GET /api/katu/servicios/{id}` · `GET /api/katu/packs[/{id}]` · `GET|POST|PATCH|DELETE /api/katu/carrito…` · `POST /api/katu/ordenes` · `POST /api/katu/ordenes/{codigo}/pagar` · `GET /api/katu/comprobantes/{id}[/pdf]` · `GET|POST|PUT|PATCH|DELETE /api/katu/admin/…` · `POST /api/katu/admin/imagenes` · `GET /api/katu/imagenes/{archivo}`.

## Páginas del ecosistema

Cada aplicación tiene su propia **página pública** (accesible sin sesión), con hero en su color, logo completo, funcionalidades, una **vista previa interactiva** y enlaces al resto del ecosistema:

| Página | Ruta | Vista previa interactiva |
|---|---|---|
| SaYana (hub) | `/sayana` | Conmutador de aplicaciones (chips clicables) |
| Katu | `/sayana/katu` | Para ti → carrito → ticket de pago |
| Kipu | `/sayana/kipu` | Timeline de expediente que avanza por estados |
| Kancha | `/sayana/kancha` | Ticket de incidencia con estados y selector de recinto |

| SaYana | Katu |
|---|---|
| ![Página SaYana](assets/evidence/fase2/16-pagina-sayana.png) | ![Página Katu](assets/evidence/fase2/17-pagina-katu.png) |
| Kipu | Kancha |
| ![Página Kipu](assets/evidence/fase2/18-pagina-kipu.png) | ![Página Kancha](assets/evidence/fase2/19-pagina-kancha.png) |

## Fase I — especificación y prototipo

Diagramas C4, ERD y secuencias en `assets/diagrams/`; wireframes en `assets/mockups/`; prototipo funcional en `prototype/` (HTML/CSS/JS con API simulada):

```bash
npx json-server --watch prototype/mock/db.json --port 3001
npx serve prototype -l 8080
```

Usuarios del prototipo (password `12345678`): estudiante@tcw.edu · tecnico@tcw.edu · supervisor@tcw.edu · admin@tcw.edu

### Evidencia del prototipo (Fase I)

| Login | Listado |
|---|---|
| ![Login](assets/evidence/01-login.png) | ![Listado](assets/evidence/02-listado-estudiante.png) |
| Filtro aplicado | Formulario |
| ![Filtro](assets/evidence/02b-listado-filtrado.png) | ![Formulario](assets/evidence/03-nueva-solicitud.png) |
| Solicitud registrada | Detalle con timeline |
| ![Registrada](assets/evidence/04-solicitud-registrada.png) | ![Detalle](assets/evidence/05-detalle-timeline.png) |
| Dashboard | Acciones de supervisor |
| ![Dashboard](assets/evidence/06-dashboard-supervisor.png) | ![Acciones](assets/evidence/07-detalle-acciones-supervisor.png) |
| Catálogos | Usuarios y roles |
| ![Catálogos](assets/evidence/08-catalogos-admin.png) | ![Usuarios](assets/evidence/09-usuarios-admin.png) |

## Demo y despliegue

- Frontend: https://sayana-frontend.vercel.app
- Backend: https://backend-production-ef5e96c5.up.railway.app
- Health: https://backend-production-ef5e96c5.up.railway.app/actuator/health
- MySQL: Railway MySQL 8.4 con volumen persistente; migraciones Flyway V1–V33.
- Uploads: volumen Railway `/app/uploads` con los archivos migrados.
- Los datos locales actuales (61 usuarios, 201 solicitudes) fueron migrados a Railway; login, salud, descarga de documentos, reseñas y dashboard verificados en producción.

## Entregables

- `SaYana/informes/ENTREGABLE_FASE1_GRUPO4.pdf` — informe de Fase I (versionado).
- `SaYana/informes/ENTREGABLE_FASES_2_3_GRUPO4_FINAL.pdf` — informe de Fases II y III (versionado).
- `SaYana/informes/PROPUESTA_PROYECTO_TALLER.pdf` — propuesta del proyecto (local).
- Informe de Fases II y III: `informes/fuentes/informe-fases-2-3.md` y `informes/ENTREGABLE_FASES_2_3_GRUPO4_FINAL.pdf`.
- Contexto completo, procesos y diagramas: `documentacion-fases-2-3/CONTEXTO_COMPLETO.md`.
- Change SDD de reseñas: archivado en `openspec/changes/archive/2026-12-05-resenas/`; especificación activa en `openspec/specs/resenas/spec.md`.
- Documentación de apoyo: `api-fase2.md`, `modelo-datos-fase2.md`, `manual-usuario-fase2.md`, `manual-tecnico-fase2.md`, `seguridad-fase2.md` y `demo-fase2.md`.

## Seguridad y notas

- Secretos por variables de entorno (`SAYANA_DB_URL`, `SAYANA_DB_USER`, `SAYANA_DB_PASS`, `SAYANA_JWT_SECRET`); en desarrollo hay valores por defecto solo para local.
- `docker compose up` está verificado en este entorno con Docker Desktop; el arranque local (`SaYana/infra/dev.sh`) sigue siendo el flujo de desarrollo diario.
- **CI**: `.github/workflows/ci.yml` construye backend, frontend e imágenes Docker. El despliegue actual usa Railway (backend + MySQL + volumen de uploads) y Vercel (frontend).

## Verificación local

- Backend: **100/100 pruebas** con MySQL local.
- E2E: **297/297 comprobaciones** en 23 scripts.
- OpenSpec: **32/32 validaciones estructurales**; advertencias RFC 2119 por specs en español.
- Reseñas y dashboard: verificación funcional en navegador local.
- Docker: build, stack completo, health, login y reseña verificados con Docker Desktop; frontend en `:8081` y MySQL en `:3307`.
