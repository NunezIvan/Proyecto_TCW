# Design — Katu v1

## Context

Monolito modular por dominio. Katu se agrega como paquete `pe.edu.unmsm.sayana.katu` y consume entidades compartidas del hub (`Usuario`, `Comprobante`) y `NotificacionService`. La referencia funcional es San Market y el modelo visual del comprobante es la boleta de la UNMSM (FISI, RUC 20148092282).

## Goals / Non-Goals

- **Goals**: catálogo con precio por perfil/facultad, trámites, packs, carrito, ticket, pago simulado, comprobante PDF y en el hub; header de módulo.
- **Non-Goals (v1)**: pasarela real, facturación SUNAT real, multi-local, cupones, integración con Kipu más allá del vínculo de datos.

## Decisions

### D1. Precio por perfil y facultad
`katu_servicio` guarda `precio_interno` y `precio_externo`; `katu_precio` sobrescribe por `facultad_codigo`. El usuario interno se detecta por `perfil_institucional` o correo `@unmsm.edu.pe`. Rango de resolución: override de facultad → interno/externo.

### D2. Carrito persistente en servidor
`katu_carrito` (1 por usuario) + `katu_carrito_item` con `precio_unitario` snapshot. El frontend mantiene un `CarritoProvider` con el contador para el badge.

### D3. Orden (ticket) y comprobante
`POST /api/katu/ordenes` toma el carrito, valida boleta (DNI 8) o factura (RUC 11 + razón social), genera `katu_orden` + `katu_orden_item` con código `P#######-##`, vigencia 24 h y vacía el carrito. Al pagar se registra `katu_pago`, se incrementa `katu_serie` (B061/F061) de forma transaccional y se crea el `Comprobante` + `comprobante_item` con `subsistema='KATU'`.

### D4. PDF del comprobante
`ComprobantePdfService` (OpenPDF) dibuja el modelo: encabezado UNMSM/FISI, caja RUC/tipo/serie, cliente, ítems, observación, QR (ZXing), totales (gravadas/exoneradas/inafectas, IGV 18%) y monto en letras. Se reutiliza desde Katu y desde *Mis comprobantes* (descarga unificada en PDF).

### D5. Header de módulo
`ModuleHeader` data-driven (`lib/moduleMenu.js`) se renderiza bajo el topbar global en rutas de módulo y muestra las opciones **centradas**. Kipu/Kancha podrán reutilizarlo con su propio menú.

### D6. Integración con el hub
Al pagar se llama a `NotificacionService.registrarEvento` y el comprobante queda disponible en *Mis comprobantes* (con `subsistema` para separarlo por aplicación).
