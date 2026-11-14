# Tasks — Katu v1

## 1. Datos
- [x] 1.1 Migración V9: categorías, servicios, precios por facultad, packs y seeds.
- [x] 1.2 Migración V10: carrito e ítems.
- [x] 1.3 Migración V11: orden, ítems, pago y series (B061/F061).
- [x] 1.4 Migración V12: comprobante con detalle (cliente, doc, observación, totales, unidad) + ítems + backfill.

## 2. Backend (Katu)
- [x] 2.1 Entidades/repositorios del dominio Katu.
- [x] 2.2 Catálogo (categorías, búsqueda, orden, paginación, precio por perfil/facultad) y packs.
- [x] 2.3 Carrito (obtener, agregar, actualizar, quitar, vaciar).
- [x] 2.4 Orden + pago simulado (Yape/Plin/tarjeta) + comprobante + notificación.
- [x] 2.5 PDF del comprobante (OpenPDF + ZXing) y descarga unificada en el wallet.

## 3. Frontend (Katu)
- [x] 3.1 Header de módulo con opciones centradas + badge del carrito.
- [x] 3.2 Catálogo y Trámites (búsqueda, categorías, orden, paginación).
- [x] 3.3 Packs y detalles de servicio/pack.
- [x] 3.4 Carrito con checkout (boleta/factura) y generación de ticket.
- [x] 3.5 Ticket con pago simulado y enlace al comprobante.
- [x] 3.6 Comprobante (vista modelo) + descarga PDF + Mis compras.

## 4. Verificación
- [x] 4.1 Tests backend: catálogo, flujo de compra, PDF, validación de factura (`KatuApiTest`).
- [x] 4.2 E2E `verify-katu.mjs` (catálogo → carrito → ticket → pago → comprobante → wallet).
- [x] 4.3 Evidencia (`48`–`51`) y `npm run build` + `mvn package`.
