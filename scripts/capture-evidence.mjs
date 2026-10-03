import puppeteer from "puppeteer";
import { mkdirSync, rmSync, existsSync } from "node:fs";

const OUT = "docs/fase-1/assets/evidencia-prototype";
mkdirSync(OUT, { recursive: true });
const BASE = "http://localhost:8080";
const wait = (ms) => new Promise((r) => setTimeout(r, ms));

const browser = await puppeteer.launch({ headless: "new", args: ["--no-sandbox"] });
const page = await browser.newPage();
await page.setViewport({ width: 1280, height: 800, deviceScaleFactor: 1.5 });
page.on("pageerror", (e) => console.log("PAGEERROR:", e.message));

const fill = async (sel, value) => {
  await page.waitForSelector(sel);
  await wait(400);
  await page.$eval(sel, (el, v) => { el.value = v; }, value);
};
const click = async (id) => {
  await page.waitForSelector("#" + id);
  await wait(200);
  await page.evaluate((s) => document.getElementById(s).click(), id);
};
const login = async (email) => {
  await page.evaluate(() => localStorage.removeItem("tcw_session"));
  await page.goto(`${BASE}/#/login`);
  await fill("#email", email);
  await fill("#password", "12345678");
  await click("entrar");
  await wait(900);
};
const shot = (name) => page.screenshot({ path: `${OUT}/${name}.png` });

await page.goto(BASE, { waitUntil: "networkidle0" });
await shot("01-login");

await fill("#email", "estudiante@tcw.edu");
await fill("#password", "12345678");
await click("entrar");
await page.waitForFunction(() => location.hash === "#/solicitudes");
await page.waitForSelector("table");
await shot("02-listado-estudiante");

const filasAntes = await page.$$eval("tbody tr", (r) => r.length);
await page.select("#f-estado", "Registrada");
await click("filtrar");
await wait(900);
const filasDespues = await page.$$eval("tbody tr", (r) => r.length);
console.log(`Verificacion filtro estado=Registrada: filas ${filasAntes} -> ${filasDespues}`);
await shot("02b-listado-filtrado");

await page.goto(`${BASE}/#/nueva`);
await fill("#descripcion", "Luces intermitentes en el laboratorio 302");
await fill("#ubicacion", "Pabellón B, Laboratorio 302");
await shot("03-nueva-solicitud");
await click("registrar");
await page.waitForFunction(() => location.hash === "#/solicitudes", { timeout: 15000 });
await page.waitForSelector("table");
await shot("04-solicitud-registrada");

await page.goto(`${BASE}/#/detalle/SOL-2026-0001`);
await page.waitForSelector(".timeline");
await shot("05-detalle-timeline");

await login("supervisor@tcw.edu");
await page.goto(`${BASE}/#/dashboard`);
await page.waitForSelector(".kpis");
await shot("06-dashboard-supervisor");

await page.goto(`${BASE}/#/detalle/SOL-2026-0002`);
await page.waitForSelector("#cambiar");
const opciones = await page.$$eval("#nuevo-estado option", (els) => els.map((e) => e.textContent));
console.log(`Transiciones ofrecidas para "En evaluacion": ${JSON.stringify(opciones)} (solo validas)`);
await shot("07-detalle-acciones-supervisor");

await login("admin@tcw.edu");
await page.goto(`${BASE}/#/catalogos`);
await page.waitForSelector(".tabs");
await shot("08-catalogos-admin");
await page.goto(`${BASE}/#/usuarios`);
await page.waitForSelector("table");
await shot("09-usuarios-admin");

await browser.close();
if (existsSync(`${OUT}/debug-fallo.png`)) rmSync(`${OUT}/debug-fallo.png`);
console.log("Evidencia capturada en " + OUT);
