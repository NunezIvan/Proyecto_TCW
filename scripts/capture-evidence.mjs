import puppeteer from "puppeteer";
import { mkdirSync } from "node:fs";

const OUT = "docs/fase-1/assets/evidencia-prototype";
mkdirSync(OUT, { recursive: true });
const BASE = "http://localhost:8080";
const wait = (ms) => new Promise((r) => setTimeout(r, ms));

const browser = await puppeteer.launch({ headless: "new", args: ["--no-sandbox"] });
const page = await browser.newPage();
await page.setViewport({ width: 1280, height: 800, deviceScaleFactor: 1.5 });

await page.goto(BASE, { waitUntil: "networkidle0" });
await page.screenshot({ path: `${OUT}/01-login.png` });

await page.type("#email", "estudiante@tcw.edu");
await page.type("#password", "12345678");
await page.click("#entrar");
await page.waitForFunction(() => location.hash === "#/solicitudes");
await page.waitForSelector("table");
await page.screenshot({ path: `${OUT}/02-listado-estudiante.png` });

await page.goto(`${BASE}/#/nueva`);
await page.waitForSelector("#descripcion");
await page.type("#descripcion", "Luces intermitentes en el laboratorio 302");
await page.type("#ubicacion", "Pabellón B, Laboratorio 302");
await page.screenshot({ path: `${OUT}/03-nueva-solicitud.png` });

await page.click("#registrar");
await wait(1600);
await page.waitForSelector("table");
await page.screenshot({ path: `${OUT}/04-solicitud-registrada.png` });

await page.goto(`${BASE}/#/detalle/SOL-2026-0001`);
await page.waitForSelector(".timeline");
await page.screenshot({ path: `${OUT}/05-detalle-timeline.png` });

await page.evaluate(() => localStorage.removeItem("tcw_session"));
await page.goto(`${BASE}/#/login`);
await page.waitForSelector("#email");
await page.type("#email", "supervisor@tcw.edu");
await page.type("#password", "12345678");
await page.click("#entrar");
await page.waitForFunction(() => location.hash === "#/solicitudes");
await page.goto(`${BASE}/#/dashboard`);
await page.waitForSelector(".kpis");
await page.screenshot({ path: `${OUT}/06-dashboard-supervisor.png` });

await page.goto(`${BASE}/#/detalle/SOL-2026-0002`);
await page.waitForSelector("#cambiar");
await page.screenshot({ path: `${OUT}/07-detalle-acciones-supervisor.png` });

await browser.close();
console.log("Evidencia capturada en " + OUT);
