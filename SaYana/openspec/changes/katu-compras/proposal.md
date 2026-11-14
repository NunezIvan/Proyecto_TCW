# Change: Katu — pagos y comercio (v1)

## Why

Katu existía solo como *placeholder*. Se necesita una primera versión **totalmente funcional** inspirada en San Market: catálogo de tasas y servicios, trámites, packs, carrito, ticket de pago, pasarela simulada y comprobante electrónico (boleta/factura) con el modelo del comprobante de la UNMSM.

## What Changes

- **Catálogo** de servicios y tasas con categorías, búsqueda, orden, paginación y **precio por perfil (interno/externo) y por facultad**.
- **Trámites** (servicios tipo `TRAMITE` que habilitan un trámite en Kipu) y **Packs** (combos con precio especial).
- **Carrito** persistente por usuario con badge en el header del módulo.
- **Ticket/orden** con código, vigencia de 24 h, boleta o factura (DNI/RUC) y detalle.
- **Pasarela simulada** (Yape / Plin / tarjeta) que confirma el pago y emite el comprobante.
- **Comprobante** con el modelo del PDF de la UNMSM (RUC 20148092282, cliente, ítems, totales, QR, monto en letras) disponible como **PDF real** y en el hub (*Mis comprobantes*).
- **Integración con el hub**: notificación al pagar y aparición del comprobante en *Mis comprobantes*.
- **Header de módulo** con las opciones centradas (`Catálogo · Trámites · Packs · Carrito`).

## Impact

- Affected specs: `katu-catalogo`, `katu-carrito`, `katu-orden`, `katu-comprobantes`.
- Affected code:
  - Backend: paquete `katu` (domain, repository, service, web, dto), migraciones `V9`–`V12`, `ComprobantePdfService` (OpenPDF + ZXing), extensión de `Usuario`/`Comprobante`.
  - Frontend: `pages/katu/*`, `components/ModuleHeader.jsx`, `lib/{katu,carrito,moduleMenu,numeroALetras}.js`, `theme/katu.css`, rutas en `App.jsx`.
