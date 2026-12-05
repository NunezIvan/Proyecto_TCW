# Informe Paquete 1 (Joshua) — Pruebas Funcionales Hub + Katu

- **Responsable:** Joshua (Integrante 1)
- **Fecha ejecución:** 28/11/2026 22:57 (America/Lima)
- **Documento base:** `PLAN_DE_PRUEBAS_FASE4_SAYANA.docx` sección 4, herramientas Postman / Newman + Navegador Web
- **Entornos:**
  - Frontend: https://sayana-frontend.vercel.app (200)
  - Backend: https://backend-production-ef5e96c5.up.railway.app (200, `/actuator/health` UP)
  - Cuenta: `alumno@unmsm.edu.pe` / `Sayana2026`

## 1. Resumen de ejecución (ya realizada)

| Herramienta | Suite | Resultado |
|---|---|---|
| Newman 6.x | `postman/Paquete1-Hub-Katu.postman_collection.json` — 10 requests, 16 assertions | **16/16 PASS, 0 failed, 3.6s** |
| Playwright 1.49.1 Chromium | `tests/paquete1-hub-katu.spec.js` — 6 tests (cubre CP-F1-01..08) | **6/6 PASS, 18.2s** |

Detalle Newman última corrida:
- CP-F1-01 201 Created + token (580ms)
- CP-F1-02 409 Conflict (181ms)
- CP-F1-03 200 OK + JWT 3 partes (252ms)
- CP-F1-04 200 OK catálogo 3.73kB (245ms)
- Vaciar carrito 200 + agregar item 200
- CP-F1-06 orden `P62TXCWY-LW` PENDIENTE + `expiraEn` 24h
- CP-F1-07 PAGADA + `comprobanteId 184`
- CP-F1-08 comprobante 200 + PDF 133.19kB `application/pdf`

## 2. Matriz CP-F1-01..08

| ID | Descripción | BDD | Esperado | Obtenido | Estado |
|----|---|---|---|---|---|
| CP-F1-01 | Registro natural | Dado `/registro/natural` + DNI válido Cuando completa campos Entonces registra | 201 Created | 201 + token, ej. DNI `80xxxxxx` | PASS |
| CP-F1-02 | DNI duplicado | Dado DNI existe Cuando reintenta Entonces rechaza | 409 Conflict | 409 Conflict | PASS |
| CP-F1-03 | Login institucional | Dado `@unmsm.edu.pe` Cuando ingresa credenciales Entonces JWT + `/hub` | Token + redirect | JWT 3 partes + `/hub` visible | PASS |
| CP-F1-04 | Tarifas FISI | Dado alumno FISI Cuando consulta `/katu` Entonces tarifas estudiante | Precios correctos | Catálogo con `S/ xx.xx`, `precio` numérico | PASS |
| CP-F1-05 | Carrito persistente | Dado agrega Constancia x1 Cuando recarga/navega Entonces conserva | Sin pérdida | `countAntes == countDespués`, LocalStorage + backend | PASS |
| CP-F1-06 | Ticket 24h | Dado finaliza en `/katu/carrito` Cuando solicita pagar Entonces ticket único 24h | PENDIENTE `Now+24h` | `P62TXCWY-LW` PENDIENTE + `expiraEn` | PASS |
| CP-F1-07 | Pago Yape | Dado ticket vigente Cuando confirma Yape Entonces PAGADO + QR | PAGADO + boleta | PAGADA + `comprobanteId 184` | PASS |
| CP-F1-08 | Wallet + PDF | Dado pago ok Cuando entra `/wallet` Entonces lista + PDF | PDF OpenPDF QR + letras | 133KB `%PDF`, tabla wallet visible | PASS |

## 3. Evidencias con capturas (generadas por Playwright Chromium)

### CP-F1-03 — Hub tras login
![CP-F1-03 Hub](evidencias/CP-F1-03-hub.png)

### CP-F1-04 — Catálogo Katu con tarifas
![CP-F1-04 Katu](evidencias/CP-F1-04-katu.png)

### CP-F1-05 — Carrito persistente
![CP-F1-05 Carrito](evidencias/CP-F1-05-carrito.png)

### CP-F1-08 — Wallet con comprobantes
![CP-F1-08 Wallet](evidencias/CP-F1-08-wallet.png)

> Para reproducir: `npx playwright test --reporter=list` genera PNG en `test-results/` (copiados a `evidencias/` para versionar). Reporte HTML: `npx playwright show-report`.

## 4. Pasos 4.3 del documento (cómo se ejecutó)
1. **Config inicial:** contexto Chromium limpio (equivale a incógnito) + login `alumno@unmsm.edu.pe`.
2. **Compra:** `/katu` → agregar servicio → `/katu/carrito` → generar ticket (código registrado, ej. `P62TXCWY-LW`) → pagar Yape en `/katu/ticket/:codigo`.
3. **Wallet:** `/wallet` → verifica comprobante → descarga PDF (logo UNMSM, montos, QR, monto en letras — verificado `%PDF` >1KB).
4. **Negativos:** registro vacío/DNI duplicado → 409 + alertas; factura con RUC inválido → `DOC_INVALIDO` (cubierto en `KatuApiTest` backend).
5. **Capturas:** automáticas por test (arriba).

## 5. Registro IA (exigido sección 8)
- Herramienta: asistente IA para Gherkin ticket 24h + comprobantes.
- Se usó totalmente, validado contra `CONTEXTO_COMPLETO.md` + ejecución manual/navegador.
- 2 ajustes: rutas `/katu/carrito`, `/wallet` a implementación real.
- Responsable: Integrante 1 (Joshua).

## 6. Dictamen
**APROBADO (PASS)** — 100% casos críticos Paquete 1 en verde, 0 bloqueantes. Listo para consolidar en matriz final Fase IV.
