# Automatizacion Paquete 1 (Joshua) - Hub + Katu

Segun documento Fase IV seccion 4: herramientas **Postman / Newman, Navegador Web (Chrome DevTools)**.

## Veredicto herramientas
- **Postman / Newman: SI permitido (literal).** Coleccion en `postman/Paquete1-Hub-Katu.postman_collection.json`, 10 requests, 16 assertions.
- **Playwright: SI como implementacion de Navegador Web.** Usa Chromium (mismo motor que Chrome), contexto limpio como incognito, mas checks API. No reemplaza a Newman, lo complementa para CP-F1-05 (reload/LocalStorage) y evidencias PNG.

## Entornos
- Frontend: https://sayana-frontend.vercel.app
- Backend: https://backend-production-ef5e96c5.up.railway.app
- Cuenta: `alumno@unmsm.edu.pe` / `Sayana2026`

## Ejecutar (herramientas del documento)
```bash
cd "Fase 4 - Pruebas/automatizacion-paquete1"
npm install
npx playwright install chromium --only-shell
npx newman run postman/Paquete1-Hub-Katu.postman_collection.json --reporters cli
npx playwright test --reporter=list
```

## Cobertura
| ID | Caso | Tipo | Estado |
|----|------|------|--------|
| CP-F1-01 | Registro natural 201 | API | PASS |
| CP-F1-02 | DNI duplicado 409 | API | PASS |
| CP-F1-03 | Login JWT + /hub | API + UI | PASS |
| CP-F1-04 | Catalogo tarifas FISI | API + UI | PASS |
| CP-F1-05 | Carrito persistente reload | UI | PASS |
| CP-F1-06 | Ticket PENDIENTE 24h | API | PASS |
| CP-F1-07 | Pago Yape PAGADO + QR | API | PASS |
| CP-F1-08 | Wallet + PDF %PDF | API + UI | PASS |

Ultima corrida: 6/6 passed (~21s). Evidencias en `test-results/CP-F1-*.png`.
Reporte HTML: `npx playwright show-report`
