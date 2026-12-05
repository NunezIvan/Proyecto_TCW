# SaYana — Contexto completo del proyecto, Fases II y III

**Sistema Web Inteligente para la Gestión Integral de Servicios Universitarios**  
**Grupo 4**  
**Curso:** Taller de Construcción de Software (TCW) — Ciclo 6  
**Alcance documental:** Fases II y III  
**Fecha de corte:** noviembre de 2026  
**Repositorio:** `NunezIvan/Proyecto_TCW`

## 1. Identificación y alcance

Este documento reúne el contexto funcional, técnico, de datos, de roles y de operación del ecosistema SaYana. Se enfoca en las **Fases II y III**:

- **Fase II:** MVP full-stack con React, Spring Boot, MySQL, identidad, roles, CRUD e integración end-to-end.
- **Fase III:** consolidación de la API REST, seguridad, Docker, CI/CD, documentación y despliegue en servicios cloud.

**Fase IV** no forma parte de este alcance: corresponde a performance, observabilidad avanzada y release final.

### 1.1 URLs de demostración

| Servicio | URL |
|---|---|
| Frontend | https://sayana-frontend.vercel.app |
| Backend | https://backend-production-ef5e96c5.up.railway.app |
| Health | https://backend-production-ef5e96c5.up.railway.app/actuator/health |
| Base de datos | MySQL en Railway, red privada |
| Archivos | Volumen Railway `/data/uploads` |

### 1.2 Usuarios de demostración

Todos usan la contraseña `Sayana2026`.

| Usuario | Rol | Ámbito |
|---|---|---|
| `admin@unmsm.edu.pe` | Administrador global | Todas las facultades |
| `admin.fisi@unmsm.edu.pe` | Administrador acotado | FISI (F0620) |
| `supervisor@unmsm.edu.pe` | Supervisor | F0620 y F0601 |
| `tecnico@unmsm.edu.pe` | Técnico en F0620 / Supervisor en F0607 | F0620, F0607 |
| `alumno@unmsm.edu.pe` | Solicitante | F0620 |
| `empresa@proveedor.demo` | Solicitante externo | Sin facultad |

## 2. Resumen ejecutivo

SaYana es un ecosistema digital para la Universidad Nacional Mayor de San Marcos que concentra pagos, trámites, espacios e incidencias en una sola identidad. El usuario accede a un Hub desde el que puede entrar a cuatro aplicaciones:

- **SaYana Hub:** identidad, notificaciones, wallet, perfil, administración y dashboard.
- **Katu:** catálogo, carrito, ticket, pago simulado y comprobante.
- **Kipu:** mesa de partes, solicitudes, requisitos, expediente, FUT y documentos.
- **Kancha:** espacios, reservas, incidencias y atención.

La solución demuestra el ciclo completo de un producto web: especificación, diseño, construcción, integración, seguridad, empaquetado y despliegue. No depende de integraciones externas para funcionar: las validaciones, los pagos y las notificaciones se resuelven dentro del backend, el frontend y la base de datos.

## 3. Problema y justificación

Las solicitudes universitarias se dispersan en correos, formularios, cajas, mesas de partes y sistemas aislados. Esto genera:

- pérdida o duplicidad de solicitudes;
- falta de trazabilidad;
- desconocimiento del responsable;
- poca visibilidad de plazos;
- dificultad para medir la atención;
- datos fragmentados entre áreas.

SaYana resuelve el problema con una identidad única, permisos por facultad, trazabilidad por estados, notificaciones centrales y una experiencia común para todos los subsistemas.

## 4. Objetivos

### 4.1 Fase II

1. Construir el MVP full-stack.
2. Implementar identidad, registro, login y autorización.
3. Implementar CRUD, relaciones, DTO, validaciones y manejo de errores.
4. Entregar los flujos de Katu, Kipu y Kancha.
5. Incorporar notificaciones, wallet, dashboard y administración.

### 4.2 Fase III

1. Documentar la API REST.
2. Aplicar seguridad por roles, ámbitos y validación de entradas.
3. Empaquetar con Docker.
4. Configurar CI/CD.
5. Desplegar frontend, backend y base de datos.
6. Publicar una demo accesible y conservar los datos de demostración.
7. Mantener una sección mínima de aseguramiento de calidad.

## 5. Actores y stakeholders

| Actor | Interés principal |
|---|---|
| Estudiante / solicitante | Registrar trámites, comprar servicios, reservar espacios, reportar incidencias |
| Docente / administrativo | Usar los mismos servicios con identidad institucional |
| Persona externa / empresa | Registrarse, comprar y solicitar servicios externos |
| Técnico | Atender bandejas y revisar requisitos |
| Supervisor | Asignar, derivar, aprobar y supervisar |
| Administrador acotado | Gestionar su facultad |
| Administrador global | Configurar el ecosistema |
| Equipo de desarrollo | Construir, desplegar y mantener |
| Universidad | Medir atención y ordenar servicios |

## 6. Glosario

| Término | Significado |
|---|---|
| Hub | Punto de entrada y capa transversal del ecosistema |
| Katu | Subsistema de pagos, tasas y comercio |
| Kipu | Subsistema de trámites y mesa de partes |
| Kancha | Subsistema de espacios e incidencias |
| Ámbito | Facultad donde se ejerce un rol |
| Adscripción | Unidad personal del usuario; no otorga permisos |
| Rol efectivo | Unión de roles globales y roles del ámbito activo |
| TUPA | Tarifario de trámites |
| FUT | Flujo único de trámite / trazabilidad del expediente |
| SLA | Plazo de atención |
| Wallet | Comprobantes emitidos por Katu |
| Boleta / factura | Tipos de comprobante de pago |

## 7. Visión funcional del ecosistema

| Subsistema | Propósito | Entradas | Salidas |
|---|---|---|---|
| Hub | Identidad y servicios transversales | Login, registro, perfil, eventos | Sesión, notificaciones, wallet, indicadores |
| Katu | Pagos y comercio | Catálogo, carrito, ticket, pago | Orden, pago, comprobante, PDF |
| Kipu | Trámites | Solicitud, requisitos, tasa | Expediente, FUT, constancia, QR |
| Kancha | Espacios e incidencias | Reserva, incidencia, foto | Reserva, ticket, atención, cierre |

Flujo macro:

```text
Usuario → Hub → Katu / Kipu / Kancha → Backend → MySQL
                    │                        │
                    └──── Notificaciones ────┘
```

![Flujo general](procesos/sayana/sayana-general.png)

## 8. Identidad, acceso y autorización

### 8.1 Login

- Comunidad UNMSM: correo `@unmsm.edu.pe` y contraseña.
- Público externo: correo libre y contraseña.
- El frontend valida el dominio del tab interno; el backend valida credenciales, estado, roles y ámbitos.
- La sesión se guarda con JWT; las peticiones usan `Authorization: Bearer <token>`.

Procesos:

- [Login](procesos/identidad/identidad-login.png)
- [Registro natural y jurídico](procesos/identidad/identidad-registro.png)
- [Perfil, contraseña y sesiones](procesos/identidad/identidad-perfil-sesiones.png)

Secuencias:

- [Login y JWT](secuencias/seq-login-jwt.png)
- [Registro con validación local](secuencias/seq-registro-local.png)
- [Rol y ámbito](secuencias/seq-rol-ambito.png)

### 8.2 Modelo de permisos

- **Roles globales:** `ADMINISTRADOR` puede operar sobre todo el ecosistema.
- **Roles por facultad:** `usuario_facultad_rol`.
- **Rol efectivo:** roles globales + roles del ámbito activo.
- **Vista para:** el solicitante queda fijo a su facultad; técnicos/supervisores/admin acotado solo entre sus ámbitos; el admin global puede elegir una facultad o “Todas”.
- **Backend:** siempre valida la facultad y el permiso; no confía solo en el frontend.

![Alcance de la vista](roles/alcance-facultades.png)

## 9. Hub

### 9.1 Funciones

- Inicio con banner, anuncios y acciones rápidas.
- Acceso a Katu, Kipu, Kancha, cuenta y administración.
- Notificaciones con contador, lectura y borrado.
- Wallet con comprobantes Katu y PDF.
- Perfil, seguridad, dispositivos y sesiones.
- Dashboard con filtros por fecha y facultad.
- Administración de usuarios, catálogos, roles, facultades y mantenimiento.

### 9.2 Procesos

- [Inicio y navegación](procesos/hub/hub-inicio.png)
- [Notificaciones](procesos/hub/hub-notificaciones.png)
- [Wallet](procesos/hub/hub-wallet.png)
- [Dashboard](procesos/hub/hub-dashboard.png)

### 9.3 Reglas principales

- Cada usuario ve solo sus notificaciones, comprobantes y perfil.
- El contador de no leídas se actualiza al leer o borrar.
- La wallet solo muestra comprobantes de Katu.
- El dashboard exige rol de supervisor o administrador y se filtra por facultad.

## 10. Katu

### 10.1 Propósito

Katu concentra el tarifario y los servicios de la universidad. Permite comprar, pagar y obtener un comprobante electrónico simulado. También se usa para pagar tasas de Kipu.

### 10.2 Funciones

- Catálogo “Para ti”, trámites y packs.
- Búsqueda, filtros, orden y paginación.
- Precio por perfil y facultad.
- Detalle de servicio o pack con cantidad.
- Carrito persistente y mini-carrito.
- Ticket con vigencia de 24 horas.
- Boleta para DNI o factura para RUC.
- Pago simulado con Yape, Plin o tarjeta.
- Comprobante con logo, QR, totales y monto en letras.
- Wallet y descarga de PDF.
- Mantenimiento de servicios, packs, categorías, precios e imágenes.

### 10.3 Procesos

- [Catálogo y precios](procesos/katu/katu-catalogo.png)
- [Carrito](procesos/katu/katu-carrito.png)
- [Compra, ticket y pago](procesos/katu/katu-compra-pago.png)
- [Comprobante](procesos/katu/katu-comprobante.png)
- [Mantenimiento](procesos/katu/katu-mantenimiento.png)
- [Permisos y ámbitos](procesos/katu/katu-permisos.png)

### 10.4 Estados

- [Orden Katu](estados/katu-orden.png)
- [Pago Katu](estados/katu-pago.png)

### 10.5 Reglas

- Un ticket vencido no se puede pagar.
- Un comprobante pertenece al usuario que lo emitió.
- El admin global edita todo; el admin acotado solo precios de su facultad.
- El supervisor consulta el mantenimiento en solo lectura.
- Los nombres Yape/Plin/BCP son etiquetas visuales de un pago interno simulado; no hay pasarela externa.

## 11. Kipu

### 11.1 Propósito

Kipu digitaliza la mesa de partes, los requisitos, la revisión documental y el expediente.

### 11.2 Funciones

- Catálogo público TUPA.
- Catálogo autenticado por facultad.
- Detalle con requisitos, cronograma y plantillas.
- Wizard de solicitud de tres pasos.
- Carga de requisitos PDF/JPG/PNG.
- Pago de tasa vinculado a Katu.
- Bandeja por unidad y facultad.
- Revisión requisito por requisito.
- Observación, corrección y versiones.
- Expediente, FUT, asignación, derivación y devolución.
- Notas internas y timeline público.
- SLA y vencimiento.
- Constancia final con QR.
- Verificación pública.
- Reembolso de tasas.
- Mantenimiento de trámites, requisitos, plantillas, rutas, dependencias y personal.

### 11.3 Procesos

- [Catálogo público](procesos/kipu/kipu-publico.png)
- [Solicitud](procesos/kipu/kipu-solicitud.png)
- [Requisitos y archivos](procesos/kipu/kipu-requisitos.png)
- [Pago de tasa](procesos/kipu/kipu-pago.png)
- [Revisión](procesos/kipu/kipu-revision.png)
- [Observación y corrección](procesos/kipu/kipu-observacion.png)
- [Expediente y FUT](procesos/kipu/kipu-expediente.png)
- [Documento y verificación](procesos/kipu/kipu-documento.png)
- [Reembolso](procesos/kipu/kipu-reembolso.png)
- [Requisitos condicionales](procesos/kipu/kipu-requisitos-condicionales.png)
- [SLA y alertas](procesos/kipu/kipu-sla.png)
- [Reportes y CSV](procesos/kipu/kipu-reportes.png)
- [Mantenimiento](procesos/kipu/kipu-mantenimiento.png)

### 11.4 Estados

- [Solicitud](estados/kipu-solicitud.png)
- [Requisito](estados/kipu-requisito.png)
- [Pago](estados/kipu-pago.png)

### 11.5 Reglas

- Una solicitud con tasa impaga no entra a la bandeja operativa.
- La aprobación exige que todos los requisitos estén vistos.
- Un requisito observado bloquea la corrección hasta reemplazar el archivo.
- El solicitante ve la traza pública; no ve notas internas.
- La derivación debe respetar la ruta y la facultad.
- El documento final solo se emite al aprobar.

## 12. Kancha

### 12.1 Propósito

Kancha gestiona espacios universitarios, reservas e incidencias.

### 12.2 Funciones

- Catálogo de espacios con categoría, capacidad y ubicación.
- Disponibilidad por fecha y bloqueos.
- Reserva con aprobación o rechazo.
- Incidencia con foto y seguimiento.
- Asignación y atención de incidencias.
- Bandejas por facultad.
- Mantenimiento de espacios y categorías.

### 12.3 Procesos

- [Espacios y disponibilidad](procesos/kancha/kancha-espacios.png)
- [Reserva y aprobación](procesos/kancha/kancha-reserva.png)
- [Incidencia y atención](procesos/kancha/kancha-incidencia.png)
- [Bandeja](procesos/kancha/kancha-bandeja.png)
- [Mantenimiento](procesos/kancha/kancha-mantenimiento.png)

### 12.4 Estados

- [Reserva](estados/kancha-reserva.png)
- [Incidencia](estados/kancha-incidencia.png)

### 12.5 Reglas

- No se permiten dos reservas en el mismo horario y espacio.
- El solicitante solo ve sus reservas e incidencias.
- El técnico atiende; el supervisor aprueba reservas y valida cierres.
- El administrador mantiene espacios y categorías.

## 13. Administración y dashboard

### 13.1 Funciones

- Usuarios: alta, edición, estado y ámbitos.
- Roles y capacidades.
- Facultades.
- Catálogos maestros.
- Dashboard general y por subsistema.
- Mantenimiento global con selector Katu/Kipu/Kancha.

### 13.2 Procesos

- [Usuarios y ámbitos](procesos/administracion/admin-usuarios.png)
- [Roles y capacidades](procesos/administracion/admin-roles.png)
- [Facultades y catálogos](procesos/administracion/admin-facultades-catalogos.png)
- [Mantenimiento global](procesos/administracion/admin-mantenimiento.png)
- [Dashboard](procesos/hub/hub-dashboard.png)

## 14. Servicios transversales

- [Notificaciones internas](procesos/transversal/transversal-notificaciones.png)
- [Archivos, PDF y QR](procesos/transversal/transversal-archivos.png)
- [Autorización y errores](procesos/transversal/transversal-errores.png)
- [Estado de notificación](estados/notificacion.png)

Reglas:

- Errores uniformes `{ error: { code, message, details } }`.
- `401` para sesión inválida; `403` para permiso insuficiente.
- Archivos PDF/JPG/PNG con límite de 2 MB.
- PDFs y constancias se generan en backend.
- Los archivos se guardan en volumen persistente.

## 15. Arquitectura

### 15.1 C4

- [Contexto](arquitectura/c4-contexto.png)
- [Contenedores](arquitectura/c4-contenedores.png)
- [Componentes backend](arquitectura/componentes-backend.png)
- [Componentes frontend](arquitectura/componentes-frontend.png)
- [Dependencias entre módulos](arquitectura/dependencias-modulos.png)
- [Seguridad](arquitectura/seguridad.png)
- [Despliegue](arquitectura/despliegue.png)

### 15.2 Frontend

- React 19 + Vite.
- React Router.
- PrimeReact.
- Contextos de sesión, vista, tema, notificaciones y carrito.
- Rutas protegidas por capacidad.
- Componentes por módulo.
- Cliente API centralizado.
- Diseño responsive y modo oscuro.


### 15.2.1 Rutas del frontend

| Ruta | Pantalla | Acceso |
|---|---|---|
| `/` | Landing pública | Público |
| `/sayana`, `/sayana/:slug` | Ecosistema | Público |
| `/acceso` | Login interno/externo | Público |
| `/registro/natural` | Registro con DNI | Público |
| `/registro/legal` | Registro con RUC | Público |
| `/kipu/tupa` | TUPA público | Público |
| `/kipu/verificar/:codigo` | Verificación de documento | Público |
| `/hub` | Inicio del Hub | Autenticado |
| `/notificaciones` | Historial de notificaciones | Autenticado |
| `/wallet` | Mis comprobantes | Autenticado |
| `/perfil` | Mi cuenta y seguridad | Autenticado |
| `/katu` | Para ti | Autenticado |
| `/katu/tramites`, `/katu/packs` | Catálogo y packs | Autenticado |
| `/katu/servicio/:id`, `/katu/pack/:id` | Detalle | Autenticado |
| `/katu/carrito` | Carrito | Autenticado + compra |
| `/katu/ticket/:codigo` | Ticket y pago | Autenticado + compra |
| `/katu/comprobante/:id` | Comprobante | Autenticado |
| `/katu/mis-compras` | Historial Katu | Autenticado + compra |
| `/kipu` | Catálogo Kipu | Autenticado |
| `/kipu/tramites/:id` | Detalle de trámite | Autenticado |
| `/kipu/solicitud/:id` | Detalle de solicitud | Autenticado/propietario/staff |
| `/kipu/mis-tramites` | Mis solicitudes | Autenticado |
| `/kipu/bandeja` | Bandeja Kipu | Técnico/Supervisor/Admin |
| `/kancha` | Inicio Kancha | Autenticado |
| `/kancha/espacios` | Catálogo de espacios | Autenticado |
| `/kancha/reservas`, `/kancha/reservas/:id` | Mis reservas / detalle | Autenticado |
| `/kancha/incidencias`, `/kancha/incidencias/:id` | Mis incidencias / detalle | Autenticado |
| `/kancha/bandeja` | Bandeja Kancha | Técnico/Supervisor/Admin |
| `/admin/usuarios` | Usuarios | Admin global/acotado |
| `/admin/tipos-documento` | Tipos de documento | Admin global |
| `/admin/roles` | Roles y matriz | Admin global |
| `/admin/facultades` | Facultades | Admin global |
| `/admin/dashboard` | Dashboard | Supervisor/Admin |
| `/admin/mantenimiento` | Mantenimiento global | Admin/Supervisor según módulo |

### 15.3.1 Módulos del backend

| Módulo | Responsabilidad |
|---|---|
| `hubidentity` | Autenticación, usuarios, personas, organizaciones, sesiones, roles, facultades, notificaciones, wallet, dashboard y administración |
| `katu` | Catálogo, precios, carrito, órdenes, pagos, comprobantes y mantenimiento |
| `kipu` | Trámites, requisitos, solicitudes, expediente, FUT, documentos y mantenimiento |
| `kancha` | Espacios, disponibilidad, reservas, incidencias y bandejas |
| `shared` | Configuración, seguridad, errores, notificaciones y utilidades comunes |

### 15.3 Backend

- Spring Boot 3.5 / Java 21.
- Monolito modular: `hubidentity`, `katu`, `kipu`, `kancha`, `shared`.
- Controller → Service → Repository.
- DTO y Bean Validation.
- Spring Security + JWT.
- Manejo global de errores.
- Flyway y JPA.
- Generación de PDF con OpenPDF y QR con ZXing.

### 15.4 Despliegue

```text
Vercel (React SPA)
       │ HTTPS
       ▼
Railway (Spring Boot)
       │ red privada
       ▼
Railway MySQL
       │
       └── Volumen /data/uploads
```

Variables:

```text
SAYANA_DB_URL
SAYANA_DB_USER
SAYANA_DB_PASS
SAYANA_JWT_SECRET
SAYANA_CORS_ORIGENES
SAYANA_UPLOADS_DIR
SAYANA_VERIFICACION_URL
VITE_API_URL
```

## 16. API REST

Base de producción: `https://backend-production-ef5e96c5.up.railway.app`
Autenticación: `Authorization: Bearer <JWT>` excepto login, registro y catálogo público de Kipu.

### 16.1 Convenciones

- JSON UTF-8.
- Códigos `200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, `500`.
- Error uniforme.
- Facultad validada contra el ámbito del usuario.

### 16.2 Catálogo de endpoints

##### Catálogo completo de la API

Base de producción: `https://backend-production-ef5e96c5.up.railway.app`
Autenticación: `Authorization: Bearer <JWT>` excepto landing, login, registro y consulta pública de Kipu.

#### Convenciones

- Respuestas exitosas: JSON del recurso o `204 No Content`.
- Error uniforme:

```json
{
  "error": {
    "code": "CODIGO",
    "message": "Mensaje legible",
    "details": ["detalle opcional"]
  }
}
```

- Códigos usados: `200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, `422`, `500`.
- Fechas ISO 8601 (`YYYY-MM-DD` o `YYYY-MM-DDTHH:mm:ss`).
- Facultad activa: parámetro `facultad` cuando el rol tiene varios ámbitos.
- El backend valida la facultad contra los ámbitos del usuario; un valor no permitido se rechaza o se corrige al ámbito válido.

#### 1. Identidad y acceso

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | `/api/hub/auth/register/natural` | Registro de persona natural con DNI | Público |
| POST | `/api/hub/auth/register/legal` | Registro de persona jurídica con RUC | Público |
| POST | `/api/hub/auth/login` | Login por correo y contraseña | Público |
| GET | `/api/hub/auth/me` | Perfil y roles del usuario autenticado | Autenticado |

Ejemplo de login:

```json
{
  "email": "alumno@unmsm.edu.pe",
  "password": "Sayana2026"
}
```

Respuesta:

```json
{
  "token": "eyJ...",
  "usuario": {
    "id": 10,
    "email": "alumno@unmsm.edu.pe",
    "nombre": "Alumno Demo"
  }
}
```

#### 2. Perfil y sesiones

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/hub/profile` | Datos completos del perfil |
| PUT | `/api/hub/profile` | Actualizar datos personales, contacto y ubicación |
| PUT | `/api/hub/profile/password` | Cambiar contraseña |
| GET | `/api/hub/profile/sessions` | Dispositivos y sesiones activas |
| DELETE | `/api/hub/profile/sessions/{id}` | Cerrar una sesión |
| DELETE | `/api/hub/profile/sessions` | Cerrar todas las demás sesiones |

#### 3. Notificaciones y wallet

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/hub/notifications` | Bandeja y contador de no leídas |
| GET | `/api/hub/notifications/{id}` | Detalle |
| POST | `/api/hub/notifications/{id}/read` | Marcar como leída |
| DELETE | `/api/hub/notifications/{id}` | Borrar una notificación |
| DELETE | `/api/hub/notifications` | Limpiar todas |
| POST | `/api/hub/notifications/simular-evento` | Generar evento de prueba |
| GET | `/api/hub/wallet` | Comprobantes Katu del usuario |
| GET | `/api/hub/wallet/{id}/descargar` | Descargar PDF |

#### 4. Administración del hub

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/api/hub/admin/users` | Listar usuarios del ámbito | ADMIN |
| POST | `/api/hub/admin/users` | Crear usuario | ADMIN |
| PUT | `/api/hub/admin/users/{id}` | Editar usuario | ADMIN |
| PATCH | `/api/hub/admin/users/{id}/estado` | Activar o desactivar | ADMIN |
| GET | `/api/hub/admin/catalogs/{catalogo}` | Catálogos: documentos, roles, parámetros | ADMIN |
| GET | `/api/hub/admin/facultades` | Facultades | ADMIN |
| POST/PUT/DELETE | `/api/hub/admin/facultades...` | CRUD de facultades | ADMIN global |
| GET | `/api/hub/facultades` | Facultades visibles para el usuario | Autenticado |
| GET | `/api/hub/admin/roles/matriz` | Matriz de capacidades | ADMIN global |
| GET | `/api/hub/dashboard/summary` | Indicadores generales | SUPERVISOR/ADMIN |
| GET | `/api/hub/dashboard/analytics` | Series y distribuciones | SUPERVISOR/ADMIN |

Parámetros del dashboard: `desde`, `hasta`, `facultad`.

#### 5. Katu

##### 5.1 Catálogo

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/katu/categorias` | Categorías activas |
| GET | `/api/katu/para-ti` | Recomendados, populares y packs |
| GET | `/api/katu/catalogo` | Catálogo con filtros y paginación |
| GET | `/api/katu/servicios/{id}` | Detalle de servicio |
| GET | `/api/katu/packs` | Listado de packs |
| GET | `/api/katu/packs/{id}` | Detalle de pack |

##### 5.2 Carrito y órdenes

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/katu/carrito` | Carrito actual |
| POST | `/api/katu/carrito/items` | Agregar ítem |
| PATCH | `/api/katu/carrito/items/{id}` | Cambiar cantidad |
| DELETE | `/api/katu/carrito/items/{id}` | Quitar ítem |
| DELETE | `/api/katu/carrito` | Vaciar carrito |
| POST | `/api/katu/ordenes` | Generar ticket |
| GET | `/api/katu/ordenes` | Mis órdenes |
| GET | `/api/katu/ordenes/{codigo}` | Detalle de orden |
| POST | `/api/katu/ordenes/{codigo}/pagar` | Pago simulado |
| GET | `/api/katu/comprobantes/{id}` | Datos del comprobante |
| GET | `/api/katu/comprobantes/{id}/pdf` | PDF del comprobante |

##### 5.3 Mantenimiento

| Recurso | Rutas |
|---|---|
| Servicios | `/api/katu/admin/servicios` (GET, POST, PUT, PATCH estado, DELETE) |
| Packs | `/api/katu/admin/packs` |
| Categorías | `/api/katu/admin/categorias` |
| Precios por facultad | `/api/katu/admin/precios` |
| Imágenes | `POST /api/katu/admin/imagenes` |

El ADMIN global edita todo; el ADMIN acotado solo precios de su facultad; el SUPERVISOR consulta.

#### 6. Kipu

##### 6.1 Catálogo público y autenticado

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/kipu/publico/tramites` | Catálogo público |
| GET | `/api/kipu/publico/tramites/{id}` | Detalle público |
| GET | `/api/kipu/publico/tramites/{id}/plantillas/{plantillaId}/archivo` | Plantilla |
| GET | `/api/kipu/categorias` | Categorías |
| GET | `/api/kipu/tramites` | Trámites de la facultad |
| GET | `/api/kipu/tramites/{id}` | Detalle |
| GET | `/api/kipu/tramites/{id}/plantillas/{plantillaId}/archivo` | Plantilla |

##### 6.2 Solicitudes

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/kipu/solicitudes` | Registrar solicitud |
| GET | `/api/kipu/solicitudes` | Mis solicitudes |
| GET | `/api/kipu/solicitudes/{id}` | Detalle y timeline |
| POST | `/api/kipu/solicitudes/{id}/requisitos/{requisitoId}/archivo` | Subir requisito |
| POST | `/api/kipu/solicitudes/{id}/corregir` | Enviar corrección |
| PATCH | `/api/kipu/solicitudes/{id}/estado` | Cambiar estado |
| POST | `/api/kipu/solicitudes/{id}/pago` | Pagar tasa |
| PATCH | `/api/kipu/solicitudes/{id}/requisitos/{requisitoId}/revision` | Revisar requisito |
| GET | `/api/kipu/solicitudes/{id}/requisitos/{requisitoId}/archivo` | Descargar requisito |
| GET | `/api/kipu/solicitudes/{id}/requisitos/{requisitoId}/versiones/{versionId}/archivo` | Descargar versión |
| GET | `/api/kipu/verificar/{codigo}` | Verificar documento emitido |
| GET | `/api/kipu/solicitudes/{id}/documentos/{documentoId}/archivo` | Descargar documento |

##### 6.3 Expediente y bandeja

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/kipu/bandeja` | Bandeja de la unidad |
| POST | `/api/kipu/solicitudes/{id}/tomar` | Asignación manual |
| PATCH | `/api/kipu/solicitudes/{id}/asignar` | Asignar responsable |
| POST | `/api/kipu/solicitudes/{id}/derivar` | Derivar a otra unidad |
| POST | `/api/kipu/solicitudes/{id}/devolver` | Devolver al paso anterior |
| GET | `/api/kipu/solicitudes/{id}/movimientos` | Timeline del expediente |
| POST | `/api/kipu/solicitudes/{id}/notas` | Nota interna |
| GET | `/api/kipu/reportes/solicitudes.csv` | Reporte CSV |

##### 6.4 Administración

| Recurso | Rutas |
|---|---|
| Trámites | `/api/kipu/admin/tramites` |
| Requisitos | `/api/kipu/admin/tramites/{id}/requisitos` |
| Plantillas | `/api/kipu/admin/tramites/{id}/plantillas` |
| Dependencias | `/api/kipu/admin/dependencias` |
| Personal | `/api/kipu/admin/dependencias/{id}/personal` |
| Ruta por trámite | `/api/kipu/admin/tramites/{id}/ruta` |
| Pagos y reembolsos | `/api/kipu/admin/pagos` |

#### 7. Kancha

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/kancha/espacios` | Catálogo de espacios |
| GET | `/api/kancha/espacios/{id}` | Detalle |
| GET | `/api/kancha/espacios/{id}/disponibilidad` | Disponibilidad por fecha |
| GET | `/api/kancha/categorias` | Categorías |
| GET | `/api/kancha/resumen` | Resumen del módulo |
| POST | `/api/kancha/reservas` | Crear reserva |
| GET | `/api/kancha/reservas` | Mis reservas |
| GET | `/api/kancha/reservas/{id}` | Detalle |
| POST | `/api/kancha/reservas/{id}/cancelar` | Cancelar |
| GET | `/api/kancha/bandeja/reservas` | Bandeja de reservas |
| PATCH | `/api/kancha/reservas/{id}/estado` | Aprobar o rechazar |
| POST | `/api/kancha/incidencias` | Registrar incidencia |
| POST | `/api/kancha/incidencias/{id}/foto` | Subir foto |
| GET | `/api/kancha/incidencias` | Mis incidencias |
| GET | `/api/kancha/incidencias/{id}` | Detalle |
| GET | `/api/kancha/incidencias/{id}/foto` | Foto |
| GET | `/api/kancha/bandeja/incidencias` | Bandeja de incidencias |
| PATCH | `/api/kancha/incidencias/{id}/asignar` | Asignar responsable |
| PATCH | `/api/kancha/incidencias/{id}/estado` | Cambiar estado |

##### 7.1 Administración de Kancha

| Recurso | Rutas |
|---|---|
| Espacios | `/api/kancha/admin/espacios` |
| Categorías | `/api/kancha/admin/categorias` |

#### 8. Matriz resumida de permisos

| Recurso | Solicitante | Técnico | Supervisor | Admin acotado | Admin global |
|---|---|---|---|---|---|
| Catálogo Katu | Sí | Sí | Sí | Sí | Sí |
| Carrito y órdenes propias | Sí | Sí | Sí | Sí | Sí |
| Mantenimiento Katu | No | No | Lectura | Precios de su facultad | Total |
| Solicitudes Kipu propias | Sí | Sí | Sí | Sí | Sí |
| Bandeja Kipu | No | Sí | Sí | Sí | Sí |
| Reservas Kancha propias | Sí | Sí | Sí | Sí | Sí |
| Bandejas Kancha | No | Sí | Sí | Sí | Sí |
| Usuarios | No | No | No | Su facultad | Todos |
| Dashboard | No | No | Su facultad | Su facultad | Global |



### 16.3 Códigos de error frecuentes

| Código | HTTP | Significado |
|---|---|---|
| `NO_AUTENTICADO` | 401 | Token ausente, vencido o inválido |
| `SIN_PERMISO` | 403 | Rol, ámbito o recurso no autorizado |
| `CREDENCIALES_INVALIDAS` | 401 | Correo/contraseña incorrectos |
| `DNI_INVALIDO` / `RUC_INVALIDO` | 400 | Documento con formato o dígito inválido |
| `CORREO_DUPLICADO` / `DOCUMENTO_DUPLICADO` | 409 | Registro ya existente |
| `DATOS_INVALIDOS` | 400 | DTO o regla de negocio inválida |
| `NO_ENCONTRADO` | 404 | Recurso inexistente |
| `ARCHIVO_INVALIDO` | 400 | Tipo, tamaño o contenido no permitido |
| `ORDEN_VENCIDA` / `ORDEN_NO_PAGABLE` | 400 | Ticket fuera de vigencia o ya pagado |
| `REQUISITOS_PENDIENTES` | 400 | Aprobación bloqueada por requisitos |
| `TRAMITE_NO_DISPONIBLE` | 400 | Trámite inactivo o fuera de facultad |
| `HORARIO_OCUPADO` | 409 | Reserva Kancha en conflicto |
| `CARRITO_VACIO` | 400 | Intento de generar ticket sin ítems |

## 17. Base de datos

### 17.1 Resumen

- Motor: MySQL 8.4.
- Esquema actual: **47 tablas**.
- Columnas: **398**.
- Claves foráneas: **69**.
- Índices: **142**.
- Migraciones: **V1–V31**.
- Datos actuales migrados a Railway.

### 17.2 Grupos

| Grupo | Tablas |
|---|---|
| Identidad | 11 |
| Servicios transversales | 3 |
| Katu | 11 |
| Kipu | 13 |
| Kancha | 7 |
| Técnicas/legado | 2 |

> `parametro` fue creada en V6 y eliminada en V7; no existe en el esquema actual. Se documenta en la historia de migraciones.
> `correo_outbox` y `flyway_schema_history` se incluyen por completitud, aunque no forman parte del flujo funcional actual.

### 17.3 Diagramas ERD

- [ERD general — 47 tablas](base-datos/completo/erd-general.png)
- [ERD identidad — columnas completas](base-datos/identidad/erd-identidad.png)
- [ERD servicios](base-datos/servicios/erd-servicios.png)
- [ERD Katu](base-datos/katu/erd-katu.png)
- [ERD Kipu](base-datos/kipu/erd-kipu.png)
- [ERD Kancha](base-datos/kancha/erd-kancha.png)
- [ERD técnico/legado](base-datos/tecnicas/erd-tecnicas.png)

### 17.4 Diccionario completo de datos


### 17.4.1 Diccionario completo por tabla

#### Identidad y seguridad

##### `auditoria`

**Propósito:** Registro de acciones y trazabilidad del sistema.  
**Filas actuales:** 2116  
**Columnas:** 8  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | YES | MUL | — | — |
| `accion` | `varchar(60)` | NO | — | — | — |
| `entidad` | `varchar(60)` | NO | — | — | — |
| `entidad_id` | `varchar(60)` | YES | — | — | — |
| `detalle` | `varchar(1000)` | YES | — | — | — |
| `ip` | `varchar(45)` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | MUL | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Índices:**
- `idx_auditoria_creado_en` (no único): `creado_en`
- `idx_auditoria_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`

##### `facultad`

**Propósito:** Facultades de la UNMSM con código y orden.  
**Filas actuales:** 22  
**Columnas:** 4  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(20)` | NO | UNI | — | — |
| `nombre` | `varchar(160)` | NO | — | — | — |
| `orden` | `int` | NO | — | 0 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_facultad_codigo` (único): `codigo`

##### `organizacion`

**Propósito:** Datos de la persona jurídica.  
**Filas actuales:** 4  
**Columnas:** 7  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `persona_juridica_id` | `bigint` | NO | UNI | — | — |
| `nombre` | `varchar(200)` | NO | — | — | — |
| `tipo` | `varchar(20)` | NO | — | EMPRESA | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |

**Claves foráneas:**
- `persona_juridica_id` → `persona.id`

**Índices:**
- `PRIMARY` (único): `id`
- `uq_organizacion_persona` (único): `persona_juridica_id`

##### `persona`

**Propósito:** Datos personales o de empresa.  
**Filas actuales:** 60  
**Columnas:** 26  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `tipo` | `varchar(10)` | NO | — | — | — |
| `tipo_documento_id` | `bigint` | NO | MUL | — | — |
| `numero_documento` | `varchar(150)` | NO | — | — | — |
| `nombres` | `varchar(120)` | YES | — | — | — |
| `apellidos` | `varchar(120)` | YES | — | — | — |
| `razon_social` | `varchar(200)` | YES | — | — | — |
| `representante_legal` | `varchar(200)` | YES | — | — | — |
| `correo` | `varchar(150)` | NO | — | — | — |
| `telefono` | `varchar(20)` | YES | — | — | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |
| `apellido_paterno` | `varchar(120)` | YES | — | — | — |
| `apellido_materno` | `varchar(120)` | YES | — | — | — |
| `correo_personal` | `varchar(150)` | YES | — | — | — |
| `celular` | `varchar(20)` | YES | — | — | — |
| `telefono_fijo` | `varchar(20)` | YES | — | — | — |
| `sexo` | `varchar(1)` | YES | — | — | — |
| `estado_civil` | `varchar(20)` | YES | — | — | — |
| `fecha_nacimiento` | `date` | YES | — | — | — |
| `direccion` | `varchar(200)` | YES | — | — | — |
| `distrito` | `varchar(100)` | YES | — | — | — |
| `provincia` | `varchar(100)` | YES | — | — | — |
| `departamento` | `varchar(100)` | YES | — | — | — |
| `referencia` | `varchar(200)` | YES | — | — | — |

**Claves foráneas:**
- `tipo_documento_id` → `tipo_documento.id`

**Índices:**
- `PRIMARY` (único): `id`
- `uq_persona_documento` (único): `tipo_documento_id, numero_documento`

##### `rol`

**Propósito:** Roles del sistema.  
**Filas actuales:** 4  
**Columnas:** 5  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(20)` | NO | UNI | — | — |
| `nombre` | `varchar(60)` | NO | — | — | — |
| `descripcion` | `varchar(200)` | YES | — | — | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_rol_codigo` (único): `codigo`

##### `sesion`

**Propósito:** Sesiones y dispositivos del usuario.  
**Filas actuales:** 2116  
**Columnas:** 9  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `token_jti` | `varchar(64)` | NO | UNI | — | — |
| `emitido_en` | `datetime(6)` | NO | — | — | — |
| `expira_en` | `datetime(6)` | NO | — | — | — |
| `revocado` | `tinyint(1)` | NO | — | 0 | — |
| `user_agent` | `varchar(300)` | YES | — | — | — |
| `ip` | `varchar(45)` | YES | — | — | — |
| `ultimo_uso` | `datetime(6)` | YES | — | — | — |

**Claves foráneas:**
- `usuario_id` → `usuario.id`

**Índices:**
- `fk_sesion_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`
- `uq_sesion_jti` (único): `token_jti`

##### `tipo_documento`

**Propósito:** Catálogo de tipos de documento.  
**Filas actuales:** 5  
**Columnas:** 4  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(10)` | NO | UNI | — | — |
| `nombre` | `varchar(60)` | NO | — | — | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_tipo_documento_codigo` (único): `codigo`

##### `usuario`

**Propósito:** Cuenta de acceso y estado.  
**Filas actuales:** 60  
**Columnas:** 12  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `persona_id` | `bigint` | NO | UNI | — | — |
| `correo` | `varchar(150)` | NO | UNI | — | — |
| `password_hash` | `varchar(100)` | NO | — | — | — |
| `perfil_institucional` | `varchar(30)` | YES | — | — | — |
| `facultad` | `varchar(120)` | YES | — | — | — |
| `unidep_codigo` | `varchar(20)` | YES | MUL | — | — |
| `organizacion_id` | `bigint` | YES | MUL | — | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |
| `ultimo_acceso` | `datetime(6)` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |

**Claves foráneas:**
- `unidep_codigo` → `facultad.codigo`
- `organizacion_id` → `organizacion.id`
- `persona_id` → `persona.id`

**Índices:**
- `fk_usuario_facultad` (no único): `unidep_codigo`
- `fk_usuario_organizacion` (no único): `organizacion_id`
- `PRIMARY` (único): `id`
- `uq_usuario_correo` (único): `correo`
- `uq_usuario_persona` (único): `persona_id`

##### `usuario_dependencia`

**Propósito:** Personal asignado a dependencias Kipu.  
**Filas actuales:** 3  
**Columnas:** 3  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `dependencia_id` | `bigint` | NO | MUL | — | — |

**Claves foráneas:**
- `dependencia_id` → `kipu_dependencia.id`
- `usuario_id` → `usuario.id`

**Índices:**
- `idx_usuario_dependencia_dependencia` (no único): `dependencia_id`
- `PRIMARY` (único): `id`
- `uq_usuario_dependencia` (único): `usuario_id, dependencia_id`

##### `usuario_facultad_rol`

**Propósito:** Rol del usuario en una facultad; base de los ámbitos.  
**Filas actuales:** 6  
**Columnas:** 4  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `rol_id` | `bigint` | NO | MUL | — | — |

**Claves foráneas:**
- `facultad_codigo` → `facultad.codigo`
- `rol_id` → `rol.id`
- `usuario_id` → `usuario.id`

**Índices:**
- `fk_ufr_rol` (no único): `rol_id`
- `idx_ufr_facultad_rol` (no único): `facultad_codigo, rol_id`
- `PRIMARY` (único): `id`
- `uq_usuario_facultad_rol` (único): `usuario_id, facultad_codigo, rol_id`

##### `usuario_rol`

**Propósito:** Roles globales del usuario.  
**Filas actuales:** 56  
**Columnas:** 2  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `usuario_id` | `bigint` | NO | PRI | — | — |
| `rol_id` | `bigint` | NO | PRI | — | — |

**Claves foráneas:**
- `rol_id` → `rol.id`
- `usuario_id` → `usuario.id`

**Índices:**
- `fk_usuario_rol_rol` (no único): `rol_id`
- `PRIMARY` (único): `usuario_id, rol_id`

#### Servicios transversales

##### `comprobante`

**Propósito:** Cabecera de boletas y facturas emitidas por Katu.  
**Filas actuales:** 180  
**Columnas:** 21  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `orden_id` | `bigint` | YES | — | — | — |
| `tipo` | `varchar(20)` | NO | — | — | — |
| `serie` | `varchar(10)` | NO | — | — | — |
| `numero` | `varchar(20)` | NO | — | — | — |
| `concepto` | `varchar(200)` | NO | — | — | — |
| `cliente_nombre` | `varchar(200)` | YES | — | — | — |
| `doc_tipo` | `varchar(10)` | YES | — | — | — |
| `doc_numero` | `varchar(20)` | YES | — | — | — |
| `razon_social` | `varchar(200)` | YES | — | — | — |
| `observacion` | `varchar(200)` | YES | — | — | — |
| `subtotal` | `decimal(10,2)` | YES | — | — | — |
| `igv` | `decimal(10,2)` | YES | — | — | — |
| `total` | `decimal(10,2)` | YES | — | — | — |
| `unidad` | `varchar(200)` | YES | — | — | — |
| `subsistema` | `varchar(20)` | NO | — | KATU | — |
| `monto` | `decimal(10,2)` | NO | — | — | — |
| `moneda` | `varchar(3)` | NO | — | PEN | — |
| `estado` | `varchar(20)` | NO | — | EMITIDO | — |
| `emitido_en` | `datetime(6)` | NO | — | — | — |

**Claves foráneas:**
- `usuario_id` → `usuario.id`

**Índices:**
- `idx_comprobante_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`

##### `comprobante_item`

**Propósito:** Ítems y montos del comprobante.  
**Filas actuales:** 180  
**Columnas:** 7  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `comprobante_id` | `bigint` | NO | MUL | — | — |
| `medida` | `varchar(20)` | NO | — | UNIDAD | — |
| `cantidad` | `int` | NO | — | — | — |
| `descripcion` | `varchar(300)` | NO | — | — | — |
| `precio_unitario` | `decimal(10,2)` | NO | — | — | — |
| `importe` | `decimal(10,2)` | NO | — | — | — |

**Claves foráneas:**
- `comprobante_id` → `comprobante.id`

**Índices:**
- `fk_comprobanteitem_comprobante` (no único): `comprobante_id`
- `PRIMARY` (único): `id`

##### `notificacion`

**Propósito:** Notificaciones internas del Hub.  
**Filas actuales:** 1959  
**Columnas:** 9  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `tipo` | `varchar(40)` | NO | — | — | — |
| `mensaje` | `varchar(300)` | NO | — | — | — |
| `subsistema` | `varchar(10)` | YES | — | — | — |
| `referencia_tipo` | `varchar(30)` | YES | — | — | — |
| `referencia_id` | `bigint` | YES | — | — | — |
| `leida` | `tinyint(1)` | NO | — | 0 | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `usuario_id` → `usuario.id`

**Índices:**
- `idx_notificacion_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`

#### Katu

##### `katu_carrito`

**Propósito:** Carrito persistente por usuario y facultad.  
**Filas actuales:** 12  
**Columnas:** 3  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | UNI | — | — |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |

**Claves foráneas:**
- `usuario_id` → `usuario.id`

**Índices:**
- `PRIMARY` (único): `id`
- `uq_katu_carrito_usuario` (único): `usuario_id`

##### `katu_carrito_item`

**Propósito:** Ítems del carrito.  
**Filas actuales:** 2  
**Columnas:** 7  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `carrito_id` | `bigint` | NO | MUL | — | — |
| `servicio_id` | `bigint` | YES | MUL | — | — |
| `pack_id` | `bigint` | YES | MUL | — | — |
| `cantidad` | `int` | NO | — | 1 | — |
| `precio_unitario` | `decimal(10,2)` | NO | — | — | — |
| `agregado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `carrito_id` → `katu_carrito.id`
- `pack_id` → `katu_pack.id`
- `servicio_id` → `katu_servicio.id`

**Índices:**
- `fk_katu_carritoitem_carrito` (no único): `carrito_id`
- `fk_katu_carritoitem_pack` (no único): `pack_id`
- `fk_katu_carritoitem_servicio` (no único): `servicio_id`
- `PRIMARY` (único): `id`

##### `katu_categoria`

**Propósito:** Categorías del catálogo Katu.  
**Filas actuales:** 7  
**Columnas:** 5  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `slug` | `varchar(60)` | NO | UNI | — | — |
| `nombre` | `varchar(120)` | NO | — | — | — |
| `icono` | `varchar(60)` | YES | — | — | — |
| `orden` | `int` | NO | — | 0 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_katu_categoria_slug` (único): `slug`

##### `katu_orden`

**Propósito:** Ticket u orden de compra.  
**Filas actuales:** 175  
**Columnas:** 24  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `codigo` | `varchar(20)` | NO | UNI | — | — |
| `estado` | `varchar(20)` | NO | — | PENDIENTE | — |
| `subtotal` | `decimal(10,2)` | NO | — | — | — |
| `igv` | `decimal(10,2)` | NO | — | — | — |
| `total` | `decimal(10,2)` | NO | — | — | — |
| `moneda` | `varchar(3)` | NO | — | PEN | — |
| `tipo_comprobante` | `varchar(10)` | NO | — | — | — |
| `doc_tipo` | `varchar(10)` | NO | — | — | — |
| `doc_numero` | `varchar(20)` | NO | — | — | — |
| `cliente_nombre` | `varchar(200)` | NO | — | — | — |
| `razon_social` | `varchar(200)` | YES | — | — | — |
| `referencia_tipo` | `varchar(30)` | YES | MUL | — | — |
| `referencia_id` | `bigint` | YES | — | — | — |
| `observacion` | `varchar(200)` | YES | — | — | — |
| `expira_en` | `datetime(6)` | NO | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `pagado_en` | `datetime(6)` | YES | — | — | — |
| `vigente_hasta` | `datetime(6)` | YES | — | — | — |
| `usado_en` | `datetime(6)` | YES | — | — | — |
| `reembolsado_en` | `datetime(6)` | YES | — | — | — |
| `reembolsado_por` | `bigint` | YES | MUL | — | — |
| `nota_reembolso` | `varchar(300)` | YES | — | — | — |

**Claves foráneas:**
- `reembolsado_por` → `usuario.id`
- `usuario_id` → `usuario.id`

**Índices:**
- `fk_katu_orden_reembolsador` (no único): `reembolsado_por`
- `idx_katu_orden_referencia` (no único): `referencia_tipo, referencia_id`
- `idx_katu_orden_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`
- `uq_katu_orden_codigo` (único): `codigo`

##### `katu_orden_item`

**Propósito:** Detalle de la orden: servicio, pack, cantidad y precio.  
**Filas actuales:** 175  
**Columnas:** 8  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `orden_id` | `bigint` | NO | MUL | — | — |
| `servicio_id` | `bigint` | YES | MUL | — | — |
| `descripcion` | `varchar(300)` | NO | — | — | — |
| `medida` | `varchar(20)` | NO | — | UNIDAD | — |
| `cantidad` | `int` | NO | — | — | — |
| `precio_unitario` | `decimal(10,2)` | NO | — | — | — |
| `importe` | `decimal(10,2)` | NO | — | — | — |

**Claves foráneas:**
- `orden_id` → `katu_orden.id`
- `servicio_id` → `katu_servicio.id`

**Índices:**
- `fk_katu_ordenitem_orden` (no único): `orden_id`
- `idx_katu_ordenitem_servicio` (no único): `servicio_id`
- `PRIMARY` (único): `id`

##### `katu_pack`

**Propósito:** Packs de servicios con precio especial.  
**Filas actuales:** 3  
**Columnas:** 7  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(30)` | NO | UNI | — | — |
| `nombre` | `varchar(200)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | YES | — | — | — |
| `imagen` | `varchar(200)` | YES | — | — | — |
| `precio` | `decimal(10,2)` | NO | — | — | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_katu_pack_codigo` (único): `codigo`

##### `katu_pack_item`

**Propósito:** Servicios incluidos en cada pack.  
**Filas actuales:** 9  
**Columnas:** 4  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `pack_id` | `bigint` | NO | MUL | — | — |
| `servicio_id` | `bigint` | NO | MUL | — | — |
| `cantidad` | `int` | NO | — | 1 | — |

**Claves foráneas:**
- `pack_id` → `katu_pack.id`
- `servicio_id` → `katu_servicio.id`

**Índices:**
- `fk_katu_packitem_pack` (no único): `pack_id`
- `fk_katu_packitem_servicio` (no único): `servicio_id`
- `PRIMARY` (único): `id`

##### `katu_pago`

**Propósito:** Pagos internos simulados de Katu.  
**Filas actuales:** 172  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `orden_id` | `bigint` | NO | MUL | — | — |
| `metodo` | `varchar(20)` | NO | — | — | — |
| `estado` | `varchar(20)` | NO | — | APROBADO | — |
| `referencia` | `varchar(60)` | NO | — | — | — |
| `pagado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `orden_id` → `katu_orden.id`

**Índices:**
- `fk_katu_pago_orden` (no único): `orden_id`
- `PRIMARY` (único): `id`

##### `katu_precio`

**Propósito:** Precio por servicio, facultad y perfil.  
**Filas actuales:** 3  
**Columnas:** 4  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `servicio_id` | `bigint` | NO | MUL | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `precio` | `decimal(10,2)` | NO | — | — | — |

**Claves foráneas:**
- `facultad_codigo` → `facultad.codigo`
- `servicio_id` → `katu_servicio.id`

**Índices:**
- `fk_katu_precio_facultad` (no único): `facultad_codigo`
- `PRIMARY` (único): `id`
- `uq_katu_precio` (único): `servicio_id, facultad_codigo`

##### `katu_serie`

**Propósito:** Correlativos de boletas y facturas.  
**Filas actuales:** 2  
**Columnas:** 4  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `tipo` | `varchar(10)` | NO | MUL | — | — |
| `serie` | `varchar(10)` | NO | — | — | — |
| `ultimo_numero` | `int` | NO | — | 0 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_katu_serie` (único): `tipo, serie`

##### `katu_servicio`

**Propósito:** Servicios y trámites vendibles.  
**Filas actuales:** 48  
**Columnas:** 11  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `categoria_id` | `bigint` | NO | MUL | — | — |
| `codigo` | `varchar(30)` | NO | UNI | — | — |
| `nombre` | `varchar(200)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | YES | — | — | — |
| `tipo` | `varchar(20)` | NO | — | SERVICIO | — |
| `precio_interno` | `decimal(10,2)` | NO | — | — | — |
| `precio_externo` | `decimal(10,2)` | NO | — | — | — |
| `incluye_tramites` | `int` | NO | — | 0 | — |
| `imagen` | `varchar(200)` | YES | — | — | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |

**Claves foráneas:**
- `categoria_id` → `katu_categoria.id`

**Índices:**
- `idx_katu_servicio_categoria` (no único): `categoria_id`
- `PRIMARY` (único): `id`
- `uq_katu_servicio_codigo` (único): `codigo`

#### Kipu

##### `kipu_dependencia`

**Propósito:** Unidades o dependencias de atención.  
**Filas actuales:** 66  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `codigo` | `varchar(20)` | NO | — | — | — |
| `nombre` | `varchar(120)` | NO | — | — | — |
| `orden` | `int` | NO | — | 0 | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |

**Claves foráneas:**
- `facultad_codigo` → `facultad.codigo`

**Índices:**
- `idx_kipu_dependencia_facultad` (no único): `facultad_codigo`
- `PRIMARY` (único): `id`
- `uq_kipu_dependencia` (único): `facultad_codigo, codigo`

##### `kipu_documento_emitido`

**Propósito:** Constancias y documentos finales con código de verificación.  
**Filas actuales:** 128  
**Columnas:** 7  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `solicitud_id` | `bigint` | NO | UNI | — | — |
| `nombre` | `varchar(200)` | NO | — | — | — |
| `archivo` | `varchar(255)` | NO | — | — | — |
| `archivo_nombre` | `varchar(255)` | NO | — | — | — |
| `codigo_verificacion` | `varchar(40)` | NO | UNI | — | — |
| `emitido_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `solicitud_id` → `kipu_solicitud.id`

**Índices:**
- `idx_kipu_doc_solicitud` (no único): `solicitud_id`
- `PRIMARY` (único): `id`
- `uq_kipu_doc_codigo` (único): `codigo_verificacion`
- `uq_kipu_doc_solicitud` (único): `solicitud_id`

##### `kipu_expediente_movimiento`

**Propósito:** Movimientos del FUT: derivación, devolución y asignación.  
**Filas actuales:** 362  
**Columnas:** 9  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `solicitud_id` | `bigint` | NO | MUL | — | — |
| `origen_dependencia_id` | `bigint` | YES | MUL | — | — |
| `destino_dependencia_id` | `bigint` | YES | MUL | — | — |
| `accion` | `varchar(40)` | NO | — | — | — |
| `actor_id` | `bigint` | YES | — | — | — |
| `nota` | `varchar(400)` | YES | — | — | — |
| `publica` | `tinyint(1)` | NO | — | 1 | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `destino_dependencia_id` → `kipu_dependencia.id`
- `origen_dependencia_id` → `kipu_dependencia.id`
- `solicitud_id` → `kipu_solicitud.id`

**Índices:**
- `fk_kipu_movimiento_destino` (no único): `destino_dependencia_id`
- `fk_kipu_movimiento_origen` (no único): `origen_dependencia_id`
- `idx_kipu_movimiento_solicitud` (no único): `solicitud_id`
- `PRIMARY` (único): `id`

##### `kipu_feriado`

**Propósito:** Feriados para el cálculo de días hábiles.  
**Filas actuales:** 0  
**Columnas:** 3  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `fecha` | `date` | NO | UNI | — | — |
| `descripcion` | `varchar(160)` | NO | — | — | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_kipu_feriado` (único): `fecha`

##### `kipu_solicitud`

**Propósito:** Cabecera de la solicitud y estado del expediente.  
**Filas actuales:** 196  
**Columnas:** 18  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(20)` | NO | UNI | — | — |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `tramite_id` | `bigint` | NO | MUL | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `dependencia_actual_id` | `bigint` | YES | MUL | — | — |
| `asignado_a` | `bigint` | YES | MUL | — | — |
| `fecha_limite` | `date` | YES | — | — | — |
| `asunto` | `varchar(200)` | NO | — | — | — |
| `estado` | `varchar(20)` | NO | — | — | — |
| `observacion` | `varchar(500)` | YES | — | — | — |
| `celular` | `varchar(20)` | YES | — | — | — |
| `correo` | `varchar(150)` | YES | — | — | — |
| `orden_id` | `bigint` | YES | UNI | — | — |
| `comprobante_id` | `bigint` | YES | — | — | — |
| `pago_estado` | `varchar(20)` | NO | — | NO_REQUIERE | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |

**Claves foráneas:**
- `asignado_a` → `usuario.id`
- `dependencia_actual_id` → `kipu_dependencia.id`
- `facultad_codigo` → `facultad.codigo`
- `orden_id` → `katu_orden.id`
- `tramite_id` → `kipu_tramite.id`
- `usuario_id` → `usuario.id`

**Índices:**
- `fk_kipu_solicitud_tramite` (no único): `tramite_id`
- `idx_kipu_solicitud_asignado` (no único): `asignado_a`
- `idx_kipu_solicitud_dependencia` (no único): `dependencia_actual_id`
- `idx_kipu_solicitud_facultad` (no único): `facultad_codigo`
- `idx_kipu_solicitud_orden` (no único): `orden_id`
- `idx_kipu_solicitud_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`
- `uq_kipu_solicitud_codigo` (único): `codigo`
- `uq_kipu_solicitud_orden` (único): `orden_id`

##### `kipu_solicitud_evento`

**Propósito:** Timeline de la solicitud.  
**Filas actuales:** 660  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `solicitud_id` | `bigint` | NO | MUL | — | — |
| `estado` | `varchar(20)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | NO | — | — | — |
| `actor_id` | `bigint` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `solicitud_id` → `kipu_solicitud.id`

**Índices:**
- `fk_kipu_evento_solicitud` (no único): `solicitud_id`
- `PRIMARY` (único): `id`

##### `kipu_solicitud_nota`

**Propósito:** Notas internas del staff.  
**Filas actuales:** 28  
**Columnas:** 5  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `solicitud_id` | `bigint` | NO | MUL | — | — |
| `actor_id` | `bigint` | NO | MUL | — | — |
| `texto` | `varchar(500)` | NO | — | — | — |
| `creada_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `actor_id` → `usuario.id`
- `solicitud_id` → `kipu_solicitud.id`

**Índices:**
- `fk_kipu_nota_actor` (no único): `actor_id`
- `idx_kipu_nota_solicitud` (no único): `solicitud_id`
- `PRIMARY` (único): `id`

##### `kipu_solicitud_requisito`

**Propósito:** Requisito presentado y su estado de revisión.  
**Filas actuales:** 447  
**Columnas:** 14  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `solicitud_id` | `bigint` | NO | MUL | — | — |
| `requisito_id` | `bigint` | YES | — | — | — |
| `dependencia_id` | `bigint` | YES | MUL | — | — |
| `condicion_perfil` | `varchar(30)` | YES | — | — | — |
| `nombre` | `varchar(160)` | NO | — | — | — |
| `admite_archivo` | `tinyint(1)` | NO | — | 1 | — |
| `estado` | `varchar(20)` | NO | — | PENDIENTE | — |
| `observacion` | `varchar(500)` | YES | — | — | — |
| `archivo` | `varchar(255)` | YES | — | — | — |
| `archivo_nombre` | `varchar(255)` | YES | — | — | — |
| `revisado_por` | `bigint` | YES | MUL | — | — |
| `revisado_en` | `datetime(6)` | YES | — | — | — |
| `orden` | `int` | NO | — | 0 | — |

**Claves foráneas:**
- `dependencia_id` → `kipu_dependencia.id`
- `revisado_por` → `usuario.id`
- `solicitud_id` → `kipu_solicitud.id`

**Índices:**
- `fk_kipu_sol_requisito_dependencia` (no único): `dependencia_id`
- `fk_kipu_sol_requisito_revisor` (no único): `revisado_por`
- `idx_kipu_sol_requisito_estado` (no único): `solicitud_id, estado`
- `PRIMARY` (único): `id`

##### `kipu_solicitud_requisito_version`

**Propósito:** Versiones de un archivo de requisito.  
**Filas actuales:** 169  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `requisito_solicitud_id` | `bigint` | NO | MUL | — | — |
| `archivo` | `varchar(255)` | NO | — | — | — |
| `archivo_nombre` | `varchar(255)` | NO | — | — | — |
| `subido_por` | `bigint` | YES | MUL | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `requisito_solicitud_id` → `kipu_solicitud_requisito.id`
- `subido_por` → `usuario.id`

**Índices:**
- `fk_kipu_version_usuario` (no único): `subido_por`
- `idx_kipu_version_requisito` (no único): `requisito_solicitud_id`
- `PRIMARY` (único): `id`

##### `kipu_tramite`

**Propósito:** Catálogo de trámites.  
**Filas actuales:** 46  
**Columnas:** 12  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(20)` | NO | UNI | — | — |
| `nombre` | `varchar(160)` | NO | — | — | — |
| `descripcion` | `varchar(1000)` | YES | — | — | — |
| `categoria_id` | `bigint` | NO | MUL | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `tipo` | `varchar(10)` | NO | — | TUPA | — |
| `katu_servicio_id` | `bigint` | YES | MUL | — | — |
| `disponible` | `tinyint(1)` | NO | — | 1 | — |
| `cronograma_inicio` | `date` | YES | — | — | — |
| `cronograma_fin` | `date` | YES | — | — | — |
| `orden` | `int` | NO | — | 0 | — |

**Claves foráneas:**
- `categoria_id` → `katu_categoria.id`
- `facultad_codigo` → `facultad.codigo`
- `katu_servicio_id` → `katu_servicio.id`

**Índices:**
- `fk_kipu_tramite_categoria` (no único): `categoria_id`
- `fk_kipu_tramite_facultad` (no único): `facultad_codigo`
- `fk_kipu_tramite_servicio` (no único): `katu_servicio_id`
- `PRIMARY` (único): `id`
- `uq_kipu_tramite_codigo` (único): `codigo`

##### `kipu_tramite_plantilla`

**Propósito:** Plantillas descargables por trámite.  
**Filas actuales:** 10  
**Columnas:** 7  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `tramite_id` | `bigint` | NO | MUL | — | — |
| `nombre` | `varchar(160)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | YES | — | — | — |
| `archivo` | `varchar(255)` | NO | — | — | — |
| `archivo_nombre` | `varchar(255)` | NO | — | — | — |
| `orden` | `int` | NO | — | 0 | — |

**Claves foráneas:**
- `tramite_id` → `kipu_tramite.id`

**Índices:**
- `fk_kipu_plantilla_tramite` (no único): `tramite_id`
- `PRIMARY` (único): `id`

##### `kipu_tramite_requisito`

**Propósito:** Requisitos definidos por trámite.  
**Filas actuales:** 94  
**Columnas:** 9  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `tramite_id` | `bigint` | NO | MUL | — | — |
| `nombre` | `varchar(160)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | YES | — | — | — |
| `obligatorio` | `tinyint(1)` | NO | — | 1 | — |
| `admite_archivo` | `tinyint(1)` | NO | — | 1 | — |
| `condicion_perfil` | `varchar(30)` | YES | — | — | — |
| `dependencia_id` | `bigint` | YES | MUL | — | — |
| `orden` | `int` | NO | — | 0 | — |

**Claves foráneas:**
- `dependencia_id` → `kipu_dependencia.id`
- `tramite_id` → `kipu_tramite.id`

**Índices:**
- `fk_kipu_requisito_dependencia` (no único): `dependencia_id`
- `fk_kipu_requisito_tramite` (no único): `tramite_id`
- `PRIMARY` (único): `id`

##### `kipu_tramite_ruta`

**Propósito:** Ruta y pasos por trámite.  
**Filas actuales:** 48  
**Columnas:** 5  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `tramite_id` | `bigint` | NO | MUL | — | — |
| `dependencia_id` | `bigint` | NO | MUL | — | — |
| `orden` | `int` | NO | — | — | — |
| `plazo_dias` | `int` | NO | — | 3 | — |

**Claves foráneas:**
- `dependencia_id` → `kipu_dependencia.id`
- `tramite_id` → `kipu_tramite.id`

**Índices:**
- `fk_kipu_ruta_dependencia` (no único): `dependencia_id`
- `PRIMARY` (único): `id`
- `uq_kipu_tramite_ruta` (único): `tramite_id, orden`

#### Kancha

##### `kancha_categoria_incidencia`

**Propósito:** Categorías de incidencias de Kancha.  
**Filas actuales:** 6  
**Columnas:** 5  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `nombre` | `varchar(120)` | NO | UNI | — | — |
| `icono` | `varchar(40)` | NO | — | pi-exclamation-circle | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |
| `orden` | `int` | NO | — | 0 | — |

**Índices:**
- `PRIMARY` (único): `id`
- `uq_kancha_categoria_nombre` (único): `nombre`

##### `kancha_espacio`

**Propósito:** Espacios reservables, capacidad y ubicación.  
**Filas actuales:** 10  
**Columnas:** 13  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(20)` | NO | UNI | — | — |
| `nombre` | `varchar(160)` | NO | — | — | — |
| `tipo` | `varchar(30)` | NO | — | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `ubicacion` | `varchar(200)` | NO | — | — | — |
| `capacidad` | `int` | NO | — | 0 | — |
| `descripcion` | `varchar(400)` | YES | — | — | — |
| `tarifa_hora` | `decimal(10,2)` | NO | — | 0.00 | — |
| `requiere_aprobacion` | `tinyint(1)` | NO | — | 1 | — |
| `activo` | `tinyint(1)` | NO | — | 1 | — |
| `orden` | `int` | NO | — | 0 | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `facultad_codigo` → `facultad.codigo`

**Índices:**
- `idx_kancha_espacio_facultad` (no único): `facultad_codigo`
- `PRIMARY` (único): `id`
- `uq_kancha_espacio_codigo` (único): `codigo`

##### `kancha_espacio_bloqueo`

**Propósito:** Bloqueos de disponibilidad por espacio y fecha.  
**Filas actuales:** 0  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `espacio_id` | `bigint` | NO | MUL | — | — |
| `inicio` | `datetime(6)` | NO | — | — | — |
| `fin` | `datetime(6)` | NO | — | — | — |
| `motivo` | `varchar(200)` | NO | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `espacio_id` → `kancha_espacio.id`

**Índices:**
- `idx_kancha_bloqueo_espacio` (no único): `espacio_id, inicio, fin`
- `PRIMARY` (único): `id`

##### `kancha_incidencia`

**Propósito:** Incidencias reportadas sobre espacios.  
**Filas actuales:** 35  
**Columnas:** 19  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(24)` | NO | UNI | — | — |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `espacio_id` | `bigint` | YES | MUL | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `categoria_id` | `bigint` | NO | MUL | — | — |
| `prioridad` | `varchar(20)` | NO | — | MEDIA | — |
| `descripcion` | `varchar(500)` | NO | — | — | — |
| `ubicacion` | `varchar(200)` | NO | — | — | — |
| `latitud` | `decimal(10,7)` | YES | — | — | — |
| `longitud` | `decimal(10,7)` | YES | — | — | — |
| `foto` | `varchar(255)` | YES | — | — | — |
| `foto_nombre` | `varchar(255)` | YES | — | — | — |
| `estado` | `varchar(20)` | NO | — | REPORTADO | — |
| `asignado_a` | `bigint` | YES | MUL | — | — |
| `observacion` | `varchar(400)` | YES | — | — | — |
| `fecha_limite` | `date` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |

**Claves foráneas:**
- `asignado_a` → `usuario.id`
- `categoria_id` → `kancha_categoria_incidencia.id`
- `espacio_id` → `kancha_espacio.id`
- `facultad_codigo` → `facultad.codigo`
- `usuario_id` → `usuario.id`

**Índices:**
- `fk_kancha_incidencia_asignado` (no único): `asignado_a`
- `fk_kancha_incidencia_categoria` (no único): `categoria_id`
- `fk_kancha_incidencia_espacio` (no único): `espacio_id`
- `idx_kancha_incidencia_facultad` (no único): `facultad_codigo`
- `idx_kancha_incidencia_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`
- `uq_kancha_incidencia_codigo` (único): `codigo`

##### `kancha_incidencia_evento`

**Propósito:** Timeline y eventos de una incidencia.  
**Filas actuales:** 138  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `incidencia_id` | `bigint` | NO | MUL | — | — |
| `estado` | `varchar(20)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | NO | — | — | — |
| `actor_id` | `bigint` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `incidencia_id` → `kancha_incidencia.id`

**Índices:**
- `idx_kancha_incidencia_evento` (no único): `incidencia_id`
- `PRIMARY` (único): `id`

##### `kancha_reserva`

**Propósito:** Reservas de espacios y su estado.  
**Filas actuales:** 36  
**Columnas:** 13  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `codigo` | `varchar(24)` | NO | UNI | — | — |
| `usuario_id` | `bigint` | NO | MUL | — | — |
| `espacio_id` | `bigint` | NO | MUL | — | — |
| `facultad_codigo` | `varchar(20)` | NO | MUL | — | — |
| `inicio` | `datetime(6)` | NO | — | — | — |
| `fin` | `datetime(6)` | NO | — | — | — |
| `motivo` | `varchar(300)` | NO | — | — | — |
| `estado` | `varchar(20)` | NO | — | PENDIENTE | — |
| `observacion` | `varchar(300)` | YES | — | — | — |
| `total` | `decimal(10,2)` | NO | — | 0.00 | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `actualizado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED on update CURRENT_TIMESTAMP(6) |

**Claves foráneas:**
- `espacio_id` → `kancha_espacio.id`
- `facultad_codigo` → `facultad.codigo`
- `usuario_id` → `usuario.id`

**Índices:**
- `idx_kancha_reserva_espacio` (no único): `espacio_id, inicio, fin`
- `idx_kancha_reserva_facultad` (no único): `facultad_codigo`
- `idx_kancha_reserva_usuario` (no único): `usuario_id`
- `PRIMARY` (único): `id`
- `uq_kancha_reserva_codigo` (único): `codigo`

##### `kancha_reserva_evento`

**Propósito:** Timeline y eventos de una reserva.  
**Filas actuales:** 71  
**Columnas:** 6  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `reserva_id` | `bigint` | NO | MUL | — | — |
| `estado` | `varchar(20)` | NO | — | — | — |
| `descripcion` | `varchar(400)` | NO | — | — | — |
| `actor_id` | `bigint` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |

**Claves foráneas:**
- `reserva_id` → `kancha_reserva.id`

**Índices:**
- `idx_kancha_reserva_evento` (no único): `reserva_id`
- `PRIMARY` (único): `id`

#### Técnicas y legado

##### `correo_outbox`

**Propósito:** Tabla histórica de eventos de correo; no se usa en el flujo actual.  
**Filas actuales:** 1878  
**Columnas:** 9  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `id` | `bigint` | NO | PRI | — | auto_increment |
| `destinatario` | `varchar(150)` | NO | MUL | — | — |
| `asunto` | `varchar(200)` | NO | — | — | — |
| `cuerpo` | `varchar(600)` | NO | — | — | — |
| `subsistema` | `varchar(20)` | YES | — | — | — |
| `referencia_tipo` | `varchar(30)` | YES | — | — | — |
| `referencia_id` | `bigint` | YES | — | — | — |
| `creado_en` | `datetime(6)` | NO | — | CURRENT_TIMESTAMP(6) | DEFAULT_GENERATED |
| `enviado` | `tinyint(1)` | NO | MUL | 0 | — |

**Índices:**
- `idx_correo_outbox_destinatario` (no único): `destinatario`
- `idx_correo_outbox_enviado` (no único): `enviado`
- `PRIMARY` (único): `id`

##### `flyway_schema_history`

**Propósito:** Control técnico de migraciones Flyway.  
**Filas actuales:** 31  
**Columnas:** 10  
| Columna | Tipo | Nulo | Clave | Default | Extra |
|---|---|---|---|---|---|
| `installed_rank` | `int` | NO | PRI | — | — |
| `version` | `varchar(50)` | YES | — | — | — |
| `description` | `varchar(200)` | NO | — | — | — |
| `type` | `varchar(20)` | NO | — | — | — |
| `script` | `varchar(1000)` | NO | — | — | — |
| `checksum` | `int` | YES | — | — | — |
| `installed_by` | `varchar(100)` | NO | — | — | — |
| `installed_on` | `timestamp` | NO | — | CURRENT_TIMESTAMP | DEFAULT_GENERATED |
| `execution_time` | `int` | NO | — | — | — |
| `success` | `tinyint(1)` | NO | MUL | — | — |

**Índices:**
- `flyway_schema_history_s_idx` (no único): `success`
- `PRIMARY` (único): `installed_rank`

### 17.4.2 Migraciones Flyway

| Versión | Descripción |
|---|---|
| V1 | identidad tablas |
| V2 | identidad seeds |
| V3 | tipo documento institucional histórico |
| V4 | ampliar numero documento |
| V5 | servicios transversales |
| V6 | parametros |
| V7 | perfil ampliado |
| V8 | comprobante subsistema |
| V9 | katu catalogo |
| V10 | katu carrito |
| V11 | katu orden pago |
| V12 | comprobante detalle |
| V13 | katu admin imagenes |
| V14 | facultades |
| V15 | roles por facultad |
| V16 | notificaciones origen |
| V17 | kipu tramites |
| V18 | catalogos ampliados |
| V19 | kipu plantillas y demo |
| V20 | revision documentos |
| V21 | normalizar aprobados previos |
| V22 | kipu pago katu |
| V23 | kipu documentos emitidos |
| V24 | correo outbox |
| V25 | kipu comprobante y reembolso |
| V26 | pago ciclo vida |
| V27 | expediente fut |
| V28 | requisito versiones |
| V29 | requisitos condicionales |
| V30 | kancha |
| V31 | limpieza referencias externas |

> `parametro` se creó en V6 y se eliminó en V7; no existe en el esquema actual. `V31` desactiva el tipo de documento institucional histórico y no elimina datos de usuarios.


## 18. Máquinas de estado

| Entidad | Estados principales | Diagrama |
|---|---|---|
| Usuario | ACTIVO / INACTIVO | [Ver](estados/usuario-sesion.png) |
| Sesión | VIGENTE / EXPIRADA / REVOCADA | [Ver](estados/usuario-sesion.png) |
| Orden Katu | PENDIENTE / PAGADA / USADA / VENCIDA / REEMBOLSO_PENDIENTE / REEMBOLSADA | [Ver](estados/katu-orden.png) |
| Pago Katu | APROBADO / USADO / REEMBOLSO_PENDIENTE / REEMBOLSADO | [Ver](estados/katu-pago.png) |
| Solicitud Kipu | REGISTRADO / EN_REVISION / OBSERVADO / CORREGIDO / APROBADO / RECHAZADO / ATENDIDO | [Ver](estados/kipu-solicitud.png) |
| Requisito Kipu | PENDIENTE / VISTO / OBSERVADO | [Ver](estados/kipu-requisito.png) |
| Pago Kipu | NO_REQUIERE / PAGO_PENDIENTE / PAGADO / USADO / REEMBOLSO_PENDIENTE / REEMBOLSADO / VENCIDO | [Ver](estados/kipu-pago.png) |
| Reserva Kancha | PENDIENTE / APROBADA / RECHAZADA / CANCELADA / ATENDIDA | [Ver](estados/kancha-reserva.png) |
| Incidencia Kancha | REPORTADO / ASIGNADO / EN_ATENCION / RESUELTO / CERRADO | [Ver](estados/kancha-incidencia.png) |
| Notificación | NO_LEIDA / LEIDA / ELIMINADA | [Ver](estados/notificacion.png) |

## 19. Roles por subsistema

### 19.1 Matriz global

![Roles globales](roles/roles-global.png)

#### Matriz textual global

| Capacidad | Solicitante | Técnico | Supervisor | Admin acotado | Admin global |
|---|---|---|---|---|---|
| Comprar en Katu | Sí | Sí | Sí | Sí | Sí |
| Solicitar en Kipu | Sí | Sí | Sí | Sí | Sí |
| Revisar Kipu | No | Sí | Sí | Sí | Sí |
| Asignar/derivar Kipu | No | No | Sí | Sí | Sí |
| Atender Kancha | No | Sí | Sí | Sí | Sí |
| Aprobar reservas | No | No | Sí | Sí | Sí |
| Mantener Katu | No | No | Lectura | Precios | Total |
| Mantener Kipu | No | No | Lectura | Sí | Sí |
| Mantener Kancha | No | No | Lectura | Sí | Sí |
| Gestionar usuarios | No | No | No | Facultad | Global |
| Ver dashboard | No | No | Facultad | Facultad | Global |
| Configuración global | No | No | No | No | Sí |


### 19.2 Hub

![Roles Hub](roles/roles-hub.png)

| Acción | Solicitante | Técnico | Supervisor | Admin acotado | Admin global |
|---|---|---|---|---|---|
| Ver Hub | Sí | Sí | Sí | Sí | Sí |
| Notificaciones propias | Sí | Sí | Sí | Sí | Sí |
| Wallet propio | Sí | Sí | Sí | Sí | Sí |
| Perfil y sesiones | Sí | Sí | Sí | Sí | Sí |
| Dashboard | No | No | Facultad | Facultad | Global |
| Usuarios | No | No | No | Facultad | Global |
| Catálogos/facultades | No | No | No | No | Sí |
| Mantenimiento | No | No | Lectura | Según módulo | Total |


### 19.3 Katu

![Roles Katu](roles/roles-katu.png)

| Acción | Solicitante | Técnico | Supervisor | Admin acotado | Admin global |
|---|---|---|---|---|---|
| Ver catálogo | Sí | Sí | Sí | Sí | Sí |
| Comprar | Sí | Sí | Sí | Sí | Sí |
| Usar carrito | Sí | Sí | Sí | Sí | Sí |
| Ver comprobante | Propio | Propio | Propio | Propio | Propio |
| Ver mantenimiento | No | No | Lectura | Sí | Sí |
| Editar precios | No | No | No | Su facultad | Global |
| Editar catálogo | No | No | No | Sí | Sí |


### 19.4 Kipu

![Roles Kipu](roles/roles-kipu.png)

| Acción | Solicitante | Técnico | Supervisor | Admin acotado | Admin global |
|---|---|---|---|---|---|
| Solicitar | Sí | Sí | Sí | Sí | Sí |
| Ver propias | Sí | Sí | Sí | Sí | Sí |
| Revisar requisitos | No | Sí | Sí | Sí | Sí |
| Tomar/asignar | No | Tomar | Sí | Sí | Sí |
| Derivar/devolver | No | No | Sí | Sí | Sí |
| Ver bandeja | No | Facultad | Facultad | Facultad | Global |
| Ver documento | Propio | Facultad | Facultad | Facultad | Global |
| Mantener trámites | No | No | Lectura | Facultad | Global |


### 19.5 Kancha

![Roles Kancha](roles/roles-kancha.png)

| Acción | Solicitante | Técnico | Supervisor | Admin acotado | Admin global |
|---|---|---|---|---|---|
| Ver espacios | Sí | Sí | Sí | Sí | Sí |
| Reservar | Sí | Sí | Sí | Sí | Sí |
| Reportar incidencia | Sí | Sí | Sí | Sí | Sí |
| Ver propias | Sí | Sí | Sí | Sí | Sí |
| Atender bandeja | No | Sí | Sí | Sí | Sí |
| Aprobar reservas | No | No | Sí | Sí | Sí |
| Asignar/cerrar incidencias | No | Sí | Sí | Sí | Sí |
| Mantener espacios | No | No | Lectura | Sí | Sí |


### 19.6 Reglas de alcance

- **Solicitante:** propios registros, facultad fija o perfil externo.
- **Técnico:** bandeja de su facultad; puede tomar y atender.
- **Supervisor:** asignación, derivación, aprobación y supervisión.
- **Admin acotado:** gestión de su facultad, sin configuración global.
- **Admin global:** todo el ecosistema.

## 20. Catálogo de procesos y casos


| Diagrama | Subsistema | Roles | Casos y ramas cubiertas |
|---|---|---|---|
| [sayana-general](procesos/sayana/sayana-general.png) | Sayana | Todos | Navegación general entre Hub, Katu, Kipu, Kancha y administración |
| [identidad-registro](procesos/identidad/identidad-registro.png) | Identidad | Visitante | Registro natural/jurídico: éxito, duplicado, documento inválido, RUC inválido |
| [identidad-login](procesos/identidad/identidad-login.png) | Identidad | Todos | Login interno/externo: éxito, dominio inválido, credenciales inválidas, inactivo |
| [identidad-perfil-sesiones](procesos/identidad/identidad-perfil-sesiones.png) | Identidad | Todos | Perfil, cambio de contraseña, sesiones, cierre propio/remoto |
| [hub-inicio](procesos/hub/hub-inicio.png) | Hub | Todos | Inicio, banner, acciones rápidas, panel, breadcrumb, cambio de módulo |
| [hub-notificaciones](procesos/hub/hub-notificaciones.png) | Hub | Todos | Listar, contar, leer, borrar una, limpiar todas, abrir detalle |
| [hub-wallet](procesos/hub/hub-wallet.png) | Hub | Todos | Wallet vacía, listar comprobantes, vista previa, PDF, propiedad |
| [hub-dashboard](procesos/hub/hub-dashboard.png) | Hub | Supervisor/Admin | Rango de fechas, facultad, indicadores, 403 |
| [katu-catalogo](procesos/katu/katu-catalogo.png) | Katu | Todos | Para ti, trámites, packs, búsqueda, filtros, orden, paginación, precio por facultad |
| [katu-carrito](procesos/katu/katu-carrito.png) | Katu | Todos | Agregar, editar cantidad, quitar, vaciar, cantidad inválida |
| [katu-compra-pago](procesos/katu/katu-compra-pago.png) | Katu | Todos | Ticket, boleta/factura, datos inválidos, métodos simulados, vencimiento, pago, Kipu |
| [katu-comprobante](procesos/katu/katu-comprobante.png) | Katu | Propietario | Comprobante, ítems, QR, logo, marca de agua, PDF, wallet |
| [katu-mantenimiento](procesos/katu/katu-mantenimiento.png) | Katu | Admin/Supervisor | CRUD servicios/packs/categorías/precios, imágenes, lectura, permisos |
| [katu-permisos](procesos/katu/katu-permisos.png) | Katu | Todos | Compra, mantenimiento, admin global/acotado, solo lectura, 403 |
| [kipu-publico](procesos/kipu/kipu-publico.png) | Kipu | Público | TUPA público, búsqueda, detalle, requisitos, plantillas sin sesión |
| [kipu-solicitud](procesos/kipu/kipu-solicitud.png) | Kipu | Solicitante | Wizard, validaciones, adjuntos, tasa, pago, registro, bandeja |
| [kipu-requisitos](procesos/kipu/kipu-requisitos.png) | Kipu | Solicitante | Archivo válido/inválido, tamaño, versión, reemplazo de observado |
| [kipu-pago](procesos/kipu/kipu-pago.png) | Kipu | Solicitante | Tasa requerida/no requerida, pago pendiente/pagado, bloqueo de bandeja |
| [kipu-revision](procesos/kipu/kipu-revision.png) | Kipu | Técnico/Supervisor | Revisión por requisito, visto/observado, aprobación, rechazo, bloqueo |
| [kipu-observacion](procesos/kipu/kipu-observacion.png) | Kipu | Técnico/Solicitante | Observación consolidada, corrección, bloqueo, reingreso |
| [kipu-expediente](procesos/kipu/kipu-expediente.png) | Kipu | Técnico/Supervisor | Asignación, tomar, derivar, devolver, notas, FUT, traza pública |
| [kipu-documento](procesos/kipu/kipu-documento.png) | Kipu | Staff/Solicitante | Aprobación, emisión, PDF, QR, verificación pública |
| [kipu-reembolso](procesos/kipu/kipu-reembolso.png) | Kipu | Admin | Rechazo pagado, reembolso pendiente, procesamiento |
| [kipu-mantenimiento](procesos/kipu/kipu-mantenimiento.png) | Kipu | Admin/Supervisor | Trámites, requisitos, plantillas, rutas, dependencias, personal, pagos |
| [kancha-espacios](procesos/kancha/kancha-espacios.png) | Kancha | Todos | Catálogo, categorías, fecha, disponibilidad, bloqueos, conflicto |
| [kancha-reserva](procesos/kancha/kancha-reserva.png) | Kancha | Solicitante/Staff | Crear, validar, aprobar, rechazar, cancelar, atender |
| [kancha-incidencia](procesos/kancha/kancha-incidencia.png) | Kancha | Solicitante/Staff | Reportar, validar foto, asignar, atender, resolver, cerrar, reabrir |
| [kancha-bandeja](procesos/kancha/kancha-bandeja.png) | Kancha | Técnico/Supervisor | Listar, filtrar, ver detalle, aprobar reservas, atender incidencias |
| [kancha-mantenimiento](procesos/kancha/kancha-mantenimiento.png) | Kancha | Admin/Supervisor | Espacios, capacidad, ubicación, categorías, lectura |
| [admin-usuarios](procesos/administracion/admin-usuarios.png) | Administración | Admin | Crear, editar, desactivar, duplicado, rol y ámbitos |
| [admin-roles](procesos/administracion/admin-roles.png) | Administración | Admin global | Roles, matriz, asignación desde usuarios |
| [admin-facultades-catalogos](procesos/administracion/admin-facultades-catalogos.png) | Administración | Admin global | Facultades, tipos de documento, roles, parámetros, ítem en uso |
| [admin-mantenimiento](procesos/administracion/admin-mantenimiento.png) | Administración | Admin/Supervisor | Selector Katu/Kipu/Kancha, edición, lectura, 403 |
| [transversal-notificaciones](procesos/transversal/transversal-notificaciones.png) | Transversal | Sistema | Evento, creación, contador, lectura, borrado |
| [transversal-archivos](procesos/transversal/transversal-archivos.png) | Transversal | Sistema | Subida, validación, volumen, PDF, QR, descarga |
| [transversal-errores](procesos/transversal/transversal-errores.png) | Transversal | Sistema | 401, 403, 400, 404, validación, recurso inexistente |
| [despliegue-operacion](procesos/sayana/despliegue-operacion.png) | Operación | Equipo | Build, Railway, Vercel, CORS, volumen, health, login |

| [kipu-requisitos-condicionales](procesos/kipu/kipu-requisitos-condicionales.png) | Kipu | Solicitante/Staff | Condición por perfil, requisito exigible/no exigible |
| [kipu-sla](procesos/kipu/kipu-sla.png) | Kipu | Sistema/Supervisor | Días hábiles, feriados, fecha límite, vencimiento, alertas |
| [kipu-reportes](procesos/kipu/kipu-reportes.png) | Kipu | Supervisor | Filtros, indicadores, exportación CSV |

## 21. Operación y despliegue

### 21.1 Railway

- MySQL administrado.
- Backend en Docker/Railpack.
- Volumen `/data` montado en `/data/uploads`.
- Variables y secretos en Railway.
- Proxy público de MySQL deshabilitado después de la migración.

### 21.2 Vercel

- SPA con rewrite para rutas profundas.
- `VITE_API_URL` de producción.
- Dominio gratuito `sayana-frontend.vercel.app`.
- Protección de despliegue desactivada para demo pública.

### 21.3 Migración de datos

- Dump de la base local con transacciones, rutinas y triggers.
- Restauración en Railway.
- Verificación de `flyway_schema_history`.
- Copia del volumen de archivos.
- Conteos actuales conservados: 60 usuarios, 196 solicitudes, 175 órdenes, 128 documentos emitidos.

### 21.4 Operación

- Health: `/actuator/health`.
- Logs: Railway.
- Backup: dump programado de MySQL.
- Archivos: backup del volumen `/data/uploads`.
- Cambios de esquema: nueva migración Flyway; no editar migraciones aplicadas.

## 22. Aseguramiento de calidad

El alcance de Fases II y III no incluye un informe de pruebas automatizadas. Se aplican:

- validaciones de DTO y reglas de negocio;
- restricciones de base de datos;
- autorización en backend;
- revisión manual de flujos;
- compilación de backend y build de frontend;
- verificación de health, login, lectura de datos y descarga de PDF en el despliegue.

## 23. Limitaciones y siguientes pasos

- Los pagos son simulados; Yape, Plin y BCP son etiquetas visuales.
- No hay recuperación de contraseña.
- No hay observabilidad avanzada; corresponde a Fase IV.
- El volumen requiere una sola instancia de backend.
- La calidad se limita a la sección acordada.
- Fase IV: performance, observabilidad, hardening y release final.

## 24. Registro de IA

El proyecto usó IA para análisis, especificación, implementación, documentación y diagramas. Las decisiones y resultados fueron revisados contra el sistema real. El detalle está en el registro de IA del proyecto.

## 25. Índice de diagramas


### 25.1 Procesos

- [sayana/despliegue-operacion.png](procesos/sayana/despliegue-operacion.png)
- [sayana/sayana-general.png](procesos/sayana/sayana-general.png)
- [identidad/identidad-login.png](procesos/identidad/identidad-login.png)
- [identidad/identidad-perfil-sesiones.png](procesos/identidad/identidad-perfil-sesiones.png)
- [identidad/identidad-registro.png](procesos/identidad/identidad-registro.png)
- [hub/hub-dashboard.png](procesos/hub/hub-dashboard.png)
- [hub/hub-inicio.png](procesos/hub/hub-inicio.png)
- [hub/hub-notificaciones.png](procesos/hub/hub-notificaciones.png)
- [hub/hub-wallet.png](procesos/hub/hub-wallet.png)
- [katu/katu-carrito.png](procesos/katu/katu-carrito.png)
- [katu/katu-catalogo.png](procesos/katu/katu-catalogo.png)
- [katu/katu-compra-pago.png](procesos/katu/katu-compra-pago.png)
- [katu/katu-comprobante.png](procesos/katu/katu-comprobante.png)
- [katu/katu-mantenimiento.png](procesos/katu/katu-mantenimiento.png)
- [katu/katu-permisos.png](procesos/katu/katu-permisos.png)
- [kipu/kipu-documento.png](procesos/kipu/kipu-documento.png)
- [kipu/kipu-expediente.png](procesos/kipu/kipu-expediente.png)
- [kipu/kipu-mantenimiento.png](procesos/kipu/kipu-mantenimiento.png)
- [kipu/kipu-observacion.png](procesos/kipu/kipu-observacion.png)
- [kipu/kipu-pago.png](procesos/kipu/kipu-pago.png)
- [kipu/kipu-publico.png](procesos/kipu/kipu-publico.png)
- [kipu/kipu-reembolso.png](procesos/kipu/kipu-reembolso.png)
- [kipu/kipu-requisitos.png](procesos/kipu/kipu-requisitos.png)
- [kipu/kipu-revision.png](procesos/kipu/kipu-revision.png)
- [kipu/kipu-solicitud.png](procesos/kipu/kipu-solicitud.png)
- [kancha/kancha-bandeja.png](procesos/kancha/kancha-bandeja.png)
- [kancha/kancha-espacios.png](procesos/kancha/kancha-espacios.png)
- [kancha/kancha-incidencia.png](procesos/kancha/kancha-incidencia.png)
- [kancha/kancha-mantenimiento.png](procesos/kancha/kancha-mantenimiento.png)
- [kancha/kancha-reserva.png](procesos/kancha/kancha-reserva.png)
- [administracion/admin-facultades-catalogos.png](procesos/administracion/admin-facultades-catalogos.png)
- [administracion/admin-mantenimiento.png](procesos/administracion/admin-mantenimiento.png)
- [administracion/admin-roles.png](procesos/administracion/admin-roles.png)
- [administracion/admin-usuarios.png](procesos/administracion/admin-usuarios.png)
- [transversal/transversal-archivos.png](procesos/transversal/transversal-archivos.png)
- [transversal/transversal-errores.png](procesos/transversal/transversal-errores.png)
- [transversal/transversal-notificaciones.png](procesos/transversal/transversal-notificaciones.png)

### 25.2 Estados

- [kancha-incidencia.png](estados/kancha-incidencia.png)
- [kancha-reserva.png](estados/kancha-reserva.png)
- [katu-orden.png](estados/katu-orden.png)
- [katu-pago.png](estados/katu-pago.png)
- [kipu-pago.png](estados/kipu-pago.png)
- [kipu-requisito.png](estados/kipu-requisito.png)
- [kipu-solicitud.png](estados/kipu-solicitud.png)
- [notificacion.png](estados/notificacion.png)
- [usuario-sesion.png](estados/usuario-sesion.png)

### 25.3 Secuencias

- [seq-admin-usuarios.png](secuencias/seq-admin-usuarios.png)
- [seq-kancha-incidencia.png](secuencias/seq-kancha-incidencia.png)
- [seq-kancha-reserva.png](secuencias/seq-kancha-reserva.png)
- [seq-katu-compra.png](secuencias/seq-katu-compra.png)
- [seq-kipu-revision-derivacion.png](secuencias/seq-kipu-revision-derivacion.png)
- [seq-kipu-solicitud-pago.png](secuencias/seq-kipu-solicitud-pago.png)
- [seq-login-jwt.png](secuencias/seq-login-jwt.png)
- [seq-pdf-qr.png](secuencias/seq-pdf-qr.png)
- [seq-registro-local.png](secuencias/seq-registro-local.png)
- [seq-rol-ambito.png](secuencias/seq-rol-ambito.png)

### 25.4 Arquitectura

- [c4-contenedores.png](arquitectura/c4-contenedores.png)
- [c4-contexto.png](arquitectura/c4-contexto.png)
- [componentes-backend.png](arquitectura/componentes-backend.png)
- [componentes-frontend.png](arquitectura/componentes-frontend.png)
- [dependencias-modulos.png](arquitectura/dependencias-modulos.png)
- [despliegue.png](arquitectura/despliegue.png)
- [seguridad.png](arquitectura/seguridad.png)

### 25.5 Roles

- [alcance-facultades.png](roles/alcance-facultades.png)
- [roles-global.png](roles/roles-global.png)
- [roles-hub.png](roles/roles-hub.png)
- [roles-kancha.png](roles/roles-kancha.png)
- [roles-katu.png](roles/roles-katu.png)
- [roles-kipu.png](roles/roles-kipu.png)

### 25.6 Base de datos

- [completo/erd-general.png](base-datos/completo/erd-general.png)
- [identidad/erd-identidad.png](base-datos/identidad/erd-identidad.png)
- [servicios/erd-servicios.png](base-datos/servicios/erd-servicios.png)
- [katu/erd-katu.png](base-datos/katu/erd-katu.png)
- [kipu/erd-kipu.png](base-datos/kipu/erd-kipu.png)
- [kancha/erd-kancha.png](base-datos/kancha/erd-kancha.png)
- [tecnicas/erd-tecnicas.png](base-datos/tecnicas/erd-tecnicas.png)

