const { test, expect } = require('@playwright/test');

const BACKEND = 'https://backend-production-ef5e96c5.up.railway.app';
const ALUMNO = { correo: 'alumno@unmsm.edu.pe', password: 'Sayana2026' };

async function loginAPI(request, correo = ALUMNO.correo, password = ALUMNO.password) {
  const res = await request.post(`${BACKEND}/api/hub/auth/login`, {
    data: { correo, password },
  });
  expect(res.status(), `login ${correo} status`).toBe(200);
  const body = await res.json();
  expect(body.token, 'token JWT presente').toBeTruthy();
  return body;
}

async function loginUI(page, request, correo = ALUMNO.correo, password = ALUMNO.password) {
  const data = await loginAPI(request, correo, password);
  await page.goto('/');
  await page.evaluate((s) => {
    localStorage.setItem('sayana.session', JSON.stringify(s));
  }, data);
  return data;
}

function dniUnico() {
  const base = Date.now() % 1000000;
  return `80${String(base).padStart(6, '0')}`;
}

test.describe.serial('PAQUETE 1 (Joshua) - Hub + Katu CP-F1-01..08', () => {
  let dniCreado;
  let correoCreado;
  let tokenAlumno;
  let ultimoComprobante = null;

  test('CP-F1-01 Registro persona natural -> 201', async ({ request }) => {
    dniCreado = dniUnico();
    correoCreado = `joshua.test.${Date.now()}@correo.com`;
    const res = await request.post(`${BACKEND}/api/hub/auth/register/natural`, {
      data: {
        dni: dniCreado,
        nombres: 'Joshua',
        apellidos: 'Prueba',
        correo: correoCreado,
        password: 'Sayana2026',
        telefono: '999111222',
      },
    });
    expect(res.status()).toBe(201);
    const body = await res.json();
    expect(body.token).toBeTruthy();
  });

  test('CP-F1-02 Registro con DNI duplicado -> 409', async ({ request }) => {
    const res = await request.post(`${BACKEND}/api/hub/auth/register/natural`, {
      data: {
        dni: dniCreado,
        nombres: 'Otro',
        apellidos: 'Duplicado',
        correo: `otro.${Date.now()}@correo.com`,
        password: 'Sayana2026',
      },
    });
    expect([409, 400]).toContain(res.status());
    if (res.status() === 409) {
      const body = await res.json();
      expect(JSON.stringify(body)).toMatch(/DUPLICADO|Conflict|conflicto/i);
    }
  });

  test('CP-F1-03 Login institucional -> JWT y /hub', async ({ page, request }) => {
    const body = await loginAPI(request);
    expect(body.token.split('.').length).toBe(3);

    await page.goto('/acceso');
    await page.locator('#correo').fill(ALUMNO.correo);
    await page.locator('#password').fill(ALUMNO.password);
    await page.getByRole('button', { name: 'Ingresar' }).click();
    await expect(page).toHaveURL(/\/hub/, { timeout: 20000 });
    await page.screenshot({ path: 'test-results/CP-F1-03-hub.png' });
  });

  test('CP-F1-04 Catalogo Katu con tarifas por facultad', async ({ page, request }) => {
    const data = await loginAPI(request);
    tokenAlumno = data.token;

    const res = await request.get(`${BACKEND}/api/katu/catalogo?tamano=10`, {
      headers: { Authorization: `Bearer ${tokenAlumno}` },
    });
    expect(res.status()).toBe(200);
    const body = await res.json();
    const contenido = body.contenido ?? body.content ?? [];
    expect(contenido.length).toBeGreaterThan(0);
    expect(Number(contenido[0].precio)).not.toBeNaN();

    await loginUI(page, request);
    await page.goto('/katu');
    await expect(page.locator('.katu-card').first()).toBeVisible({ timeout: 20000 });
    await expect(page.getByText(/S\/\s*\d+\.\d{2}/).first()).toBeVisible();
    await page.screenshot({ path: 'test-results/CP-F1-04-katu.png' });
  });

  test('CP-F1-05 Carrito persistente tras reload', async ({ page, request }) => {
    await loginUI(page, request);
    await page.goto('/katu');
    await expect(page.locator('.katu-card').first()).toBeVisible({ timeout: 20000 });

    const agregar = page.locator('button[aria-label^="Agregar "]').first();
    await agregar.click();
    await page.waitForTimeout(1500);

    await page.goto('/katu/carrito');
    await expect(page.locator('.katu-carrito-item').first()).toBeVisible({ timeout: 20000 });
    const conteoAntes = await page.locator('.katu-carrito-item').count();
    await page.screenshot({ path: 'test-results/CP-F1-05-carrito.png' });

    await page.reload();
    await expect(page.locator('.katu-carrito-item').first()).toBeVisible({ timeout: 20000 });
    const conteoDespues = await page.locator('.katu-carrito-item').count();
    expect(conteoDespues).toBe(conteoAntes);
  });

  test('CP-F1-06 Ticket 24h + CP-F1-07 pago Yape + CP-F1-08 comprobante PDF', async ({ page, request }) => {
    const data = await loginAPI(request);
    const token = data.token;
    const headers = { Authorization: `Bearer ${token}` };

    await request.delete(`${BACKEND}/api/katu/carrito`, { headers });

    const add = await request.post(`${BACKEND}/api/katu/carrito/items`, {
      headers: { ...headers, 'Content-Type': 'application/json' },
      data: { servicioId: 1, cantidad: 1 },
    });
    expect(add.status()).toBe(200);

    const ordenRes = await request.post(`${BACKEND}/api/katu/ordenes`, {
      headers: { ...headers, 'Content-Type': 'application/json' },
      data: { tipoComprobante: 'BOLETA', docNumero: '70000004' },
    });
    expect(ordenRes.status()).toBe(200);
    const orden = await ordenRes.json();
    expect(orden.estado).toBe('PENDIENTE');
    expect(orden.codigo).toMatch(/^P[A-Z0-9]{7}-[A-Z0-9]{2}$/);
    expect(orden.expiraEn, 'expiraEn 24h presente').toBeTruthy();

    const pagarRes = await request.post(`${BACKEND}/api/katu/ordenes/${orden.codigo}/pagar`, {
      headers: { ...headers, 'Content-Type': 'application/json' },
      data: { metodo: 'YAPE' },
    });
    expect(pagarRes.status()).toBe(200);
    const pago = await pagarRes.json();
    expect(pago.estado).toBe('PAGADA');
    expect(pago.comprobanteId).not.toBeNull();
    ultimoComprobante = pago.comprobanteId;

    const compRes = await request.get(`${BACKEND}/api/katu/comprobantes/${pago.comprobanteId}`, { headers });
    expect(compRes.status()).toBe(200);

    const pdfRes = await request.get(`${BACKEND}/api/katu/comprobantes/${pago.comprobanteId}/pdf`, { headers });
    expect(pdfRes.status()).toBe(200);
    expect(pdfRes.headers()['content-type']).toContain('application/pdf');
    const pdfBytes = await pdfRes.body();
    expect(pdfBytes.slice(0, 4).toString()).toBe('%PDF');
    expect(pdfBytes.length).toBeGreaterThan(1000);

    await loginUI(page, request);
    await page.goto('/wallet');
    await expect(page.getByText(/Mis comprobantes Katu/).first()).toBeVisible({ timeout: 20000 });
    await page.screenshot({ path: 'test-results/CP-F1-08-wallet.png', fullPage: true });
  });
});
