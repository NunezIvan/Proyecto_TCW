# Tasks

## 1. Estructura del frontend y design system

- [ ] 1.1 Crear `frontend/` con Vite + React e integrar PrimeReact con la plantilla Sakai (tema claro); verificación: `npm run dev` levanta sin errores y la plantilla base renderiza.
- [ ] 1.2 Definir los tokens SaYana (paleta, tipografía Poppins/Arial, radios y sombras) y aplicarlos al tema; verificación: una página de prueba usa los colores y fuentes correctos.
- [ ] 1.3 Configurar el router con rutas públicas y protegidas y el layout del hub; verificación: navegar entre una ruta pública y una protegida redirige según sesión.

## 2. Landing hero pública

- [ ] 2.1 Construir el hero con imagen del campus (Wikimedia Commons/Unsplash, con atribución), titular y overlay guinda; verificación: la imagen carga optimizada y con licencia documentada.
- [ ] 2.2 Implementar el ruteo por audiencia en dos paneles (Comunidad UNMSM / Público externo); verificación: cada panel navega a su flujo de acceso.
- [ ] 2.3 Implementar la banda de módulos K (Katu, Kipu, Kancha) y la banda de datos institucionales; verificación: los tres módulos muestran su color y descripción.
- [ ] 2.4 Validar responsive (móvil y desktop) y accesibilidad básica (contraste, foco, alt); verificación: sin desbordes en 390px y contraste AA en textos.

## 3. Backend: identidad dual

- [ ] 3.1 Crear `backend/` con Spring Boot y el módulo `hub-identity` por capas; verificación: la aplicación levanta y expone `/actuator/health`.
- [ ] 3.2 Implementar las entidades y migraciones Flyway de identidad (persona, tipo_documento, usuario, rol, organizacion, sesion, auditoria) con seeds; verificación: las migraciones corren sobre MySQL en Docker.
- [ ] 3.3 Implementar los adaptadores simulados `ReniecAdapter`, `SunatAdapter` y `SsoAdapter`; verificación: pruebas unitarias de validación de DNI/RUC y de correo institucional.
- [ ] 3.4 Implementar los endpoints de registro (natural y legal), login y SSO con emisión de JWT y manejo de duplicados; verificación: pruebas de API con casos felices y errores (400/401/409).
- [ ] 3.5 Implementar roles/permisos por módulo y `/auth/me`; verificación: petición sin permiso responde 403 y con token válido devuelve el perfil.

## 4. Frontend: identidad dual

- [ ] 4.1 Implementar el flujo SSO interno simulado con validación de dominio `@unmsm.edu.pe`; verificación: correo institucional ingresa y correo externo es rechazado en esa vía.
- [ ] 4.2 Implementar registro (natural DNI y jurídica RUC) con validaciones y manejo de errores del API; verificación: DNI/RUC inválidos muestran el mensaje del backend.
- [ ] 4.3 Implementar login externo, almacenamiento de sesión y guardas de rol en el router; verificación: rutas protegidas redirigen sin sesión y bloquean por rol.

## 5. App switcher y transiciones

- [ ] 5.1 Implementar el conmutador de aplicaciones con las apps permitidas por rol; verificación: un rol sin acceso a Katu no ve esa opción.
- [ ] 5.2 Implementar las transiciones animadas (Framer Motion) con el color del módulo destino y soporte de `prefers-reduced-motion`; verificación: el cambio Hub -> Kancha anima y se desactiva con movimiento reducido.
- [ ] 5.3 Implementar el indicador persistente del módulo activo; verificación: el nombre y color del módulo permanecen visibles al navegar.

## 6. Servicios transversales del hub

- [ ] 6.1 Implementar en el backend la bandeja de notificaciones (listar, contador, marcar leída) y el evento simulado de cambio de estado; verificación: pruebas de API del ciclo completo.
- [ ] 6.2 Implementar en el frontend la bandeja con contador y estado de lectura; verificación: marcar como leída reduce el contador.
- [ ] 6.3 Implementar la wallet de comprobantes (listado y descarga) con estado vacío; verificación: con y sin comprobantes la vista responde correctamente.

## 7. Administración y dashboard del hub

- [ ] 7.1 Implementar la gestión de usuarios y roles (alta, edición, activar/desactivar, duplicados) en API y UI; verificación: alta duplicada responde 409 y se muestra en pantalla.
- [ ] 7.2 Implementar los catálogos transversales con regla de no eliminación en uso; verificación: eliminar un ítem en uso se rechaza y se ofrece desactivar.
- [ ] 7.3 Implementar el dashboard de indicadores del hub con rango de fechas y control de acceso; verificación: supervisor ve indicadores y solicitante recibe 403.

## 8. Integración, evidencia y documentación

- [ ] 8.1 Crear `infra/docker-compose.yml` con MySQL y el script de arranque del backend y frontend; verificación: `docker compose up` deja la base operativa y el seed cargado.
- [ ] 8.2 Ejecutar el flujo end-to-end (landing -> registro/login -> hub -> notificación -> dashboard) y capturar evidencia; verificación: capturas guardadas en `assets/evidence/`.
- [ ] 8.3 Actualizar el README con la estructura del ecosistema, los comandos de ejecución y los usuarios de prueba; verificación: los comandos documentados funcionan tal cual.
- [ ] 8.4 Registrar el uso de IA de esta fase y verificar los escenarios Gherkin contra la implementación; verificación: registro actualizado y escenarios marcados como cubiertos o pendientes.
