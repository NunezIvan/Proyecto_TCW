import { mkdirSync, writeFileSync } from "node:fs";

const OUT = "docs/fase-1/assets/wireframes";
mkdirSync(OUT, { recursive: true });

const C = {
  bg: "#F1F5F9", card: "#FFFFFF", border: "#CBD5E1", line: "#E2E8F0",
  text: "#0F172A", muted: "#64748B", primary: "#2563EB", primarySoft: "#DBEAFE",
  accent: "#F59E0B", success: "#16A34A", warning: "#D97706", danger: "#DC2626",
  violet: "#7C3AED", slate: "#64748B", headerBg: "#1E3A8A", soft: "#F8FAFC"
};

const esc = (s) => String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
const rect = (x, y, w, h, o = {}) => {
  const { fill = C.card, stroke = C.border, rx = 6, sw = 1.5, dash = "" } = o;
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${rx}" fill="${fill}" stroke="${stroke}" stroke-width="${sw}"${dash ? ` stroke-dasharray="${dash}"` : ""}/>`;
};
const txt = (x, y, s, o = {}) => {
  const { size = 13, color = C.text, weight = 400, anchor = "start" } = o;
  return `<text x="${x}" y="${y}" font-size="${size}" fill="${color}" font-weight="${weight}" text-anchor="${anchor}">${esc(s)}</text>`;
};
const label = (x, y, s) => txt(x, y, s, { size: 12, color: C.muted, weight: 600 });
const field = (x, y, w, lab, ph = "", h = 38) =>
  label(x, y - 6, lab) + rect(x, y, w, h) + (ph ? txt(x + 10, y + h / 2 + 4, ph, { size: 12, color: C.muted }) : "");
const btn = (x, y, w, lab, primary = true, h = 40) =>
  rect(x, y, w, h, { fill: primary ? C.primary : C.card, stroke: primary ? C.primary : C.border, rx: 8 }) +
  txt(x + w / 2, y + h / 2 + 5, lab, { size: 13, weight: 600, color: primary ? "#FFFFFF" : C.text, anchor: "middle" });
const badgeW = (s) => s.length * 7 + 18;
const badge = (x, y, s, color) =>
  rect(x, y, badgeW(s), 22, { fill: color, stroke: color, rx: 11 }) +
  txt(x + badgeW(s) / 2, y + 15, s, { size: 11, weight: 700, color: "#FFFFFF", anchor: "middle" });
const vline = (x1, y1, x2, y2, color = C.line) => `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${color}" stroke-width="1.5"/>`;
const note = (x, y, s) => txt(x, y, "* " + s, { size: 11.5, color: C.accent, weight: 600 });
const dots = (x, y, n, active) => Array.from({ length: n }, (_, i) =>
  `<circle cx="${x + i * 18}" cy="${y}" r="5" fill="${i < active ? C.success : C.line}"/>`).join("");
const barH = (x, y, w, val, max, color = C.primary) => rect(x, y, Math.round((val / max) * w), 14, { fill: color, stroke: color, rx: 3 }) + txt(x + w + 8, y + 12, String(val), { size: 11, color: C.muted });
const barV = (x, y, base, val, max, color = C.primary) => {
  const h = Math.round((val / max) * 140);
  return rect(x, base - h, 34, h, { fill: color, stroke: color, rx: 4 }) + txt(x + 17, base + 16, String(val), { size: 11, color: C.muted, anchor: "middle" });
};
const imgPlaceholder = (x, y, w, h, lab = "imagen") =>
  rect(x, y, w, h, { dash: "6 4", fill: C.soft }) + vline(x, y, x + w, y + h) + vline(x + w, y, x, y + h) +
  txt(x + w / 2, y + h / 2 + 4, lab, { size: 11, color: C.muted, anchor: "middle" });

const sidebarItems = ["Mis solicitudes", "Nueva solicitud", "Gestión", "Dashboard", "Usuarios", "Administración"];
const shell = (title, role, active, content, notes = []) => {
  const nav = sidebarItems.map((it, i) => {
    const y = 118 + i * 46;
    const on = it === active;
    return (on ? rect(12, y - 26, 196, 38, { fill: C.primarySoft, stroke: C.primarySoft, rx: 8 }) : "") +
      txt(30, y, it, { size: 13, weight: on ? 700 : 500, color: on ? C.primary : C.muted });
  }).join("");
  const notesStr = notes.map((n, i) => txt(1256, 748 + i * 22, "* " + n, { size: 11.5, color: C.accent, weight: 600, anchor: "end" })).join("");
  return `<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="800" viewBox="0 0 1280 800" font-family="Segoe UI, Arial, sans-serif">
${rect(0, 0, 1280, 800, { fill: C.bg, stroke: C.bg, rx: 0 })}
${rect(0, 0, 1280, 64, { fill: C.card, stroke: C.card, rx: 0 })}${vline(0, 64, 1280, 64)}
${rect(24, 16, 32, 32, { fill: C.headerBg, stroke: C.headerBg, rx: 8 })}${txt(40, 38, "TCW", { size: 12, weight: 700, color: "#FFFFFF", anchor: "middle" })}
${txt(64, 39, "Servicios Universitarios", { size: 12, weight: 600, color: C.muted })}
${rect(1080, 16, 176, 32, { fill: C.soft, stroke: C.line, rx: 16 })}<circle cx="1100" cy="32" r="10" fill="${C.primarySoft}" stroke="${C.primary}"/>${txt(1118, 37, role, { size: 12, color: C.text, weight: 600 })}
${rect(0, 64, 220, 736, { fill: C.card, stroke: C.card, rx: 0 })}${vline(220, 64, 220, 800)}
${nav}
${txt(244, 46, title, { size: 20, weight: 700 })}
${content}
${notesStr}
</svg>`;
};
const mobile = (title, content) => `<svg xmlns="http://www.w3.org/2000/svg" width="390" height="780" viewBox="0 0 390 780" font-family="Segoe UI, Arial, sans-serif">
${rect(0, 0, 390, 780, { fill: C.bg, stroke: C.bg, rx: 0 })}
${rect(8, 8, 374, 764, { fill: C.card, stroke: C.border, rx: 24, sw: 2 })}
${rect(170, 18, 50, 6, { fill: C.line, stroke: C.line, rx: 3 })}
${txt(24, 48, "9:41", { size: 11, weight: 700, color: C.muted })}${txt(366, 48, "▮▮▮", { size: 9, color: C.muted, anchor: "end" })}
${txt(24, 82, title, { size: 16, weight: 700 })}
${vline(24, 94, 366, 94)}
${content}
</svg>`;

const loginD = `<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="800" viewBox="0 0 1280 800" font-family="Segoe UI, Arial, sans-serif">
${rect(0, 0, 1280, 800, { fill: C.bg, stroke: C.bg, rx: 0 })}
${rect(440, 160, 400, 420, { rx: 14 })}
${rect(600, 190, 80, 80, { fill: C.headerBg, stroke: C.headerBg, rx: 18 })}${txt(640, 238, "TCW", { size: 20, weight: 700, color: "#FFFFFF", anchor: "middle" })}
${txt(640, 300, "Iniciar sesión", { size: 20, weight: 700, anchor: "middle" })}
${txt(640, 322, "Sistema de Servicios Universitarios", { size: 12, color: C.muted, anchor: "middle" })}
${field(480, 356, 320, "Correo institucional", "usuario@universidad.edu.pe")}
${field(480, 428, 320, "Contraseña", "••••••••")}
${btn(480, 490, 320, "Ingresar")}
${txt(640, 556, "¿No tienes cuenta? Regístrate", { size: 12.5, color: C.primary, weight: 600, anchor: "middle" })}
${note(900, 240, "Validación de campos obligatorios")}
${note(900, 264, "Credenciales inválidas → mensaje genérico")}
${note(900, 288, "Sesión expirada → reingreso")}
${note(900, 312, "Redirección según rol")}
</svg>`;
const loginM = mobile("Iniciar sesión", `
${rect(40, 130, 310, 420, { rx: 14 })}
${rect(165, 160, 60, 60, { fill: C.headerBg, stroke: C.headerBg, rx: 14 })}${txt(195, 197, "TCW", { size: 16, weight: 700, color: "#FFFFFF", anchor: "middle" })}
${field(64, 270, 262, "Correo institucional", "usuario@universidad.edu.pe")}
${field(64, 342, 262, "Contraseña", "••••••••")}
${btn(64, 410, 262, "Ingresar")}
${txt(195, 480, "¿No tienes cuenta? Regístrate", { size: 12, color: C.primary, weight: 600, anchor: "middle" })}
${note(24, 600, "Validaciones y mensaje genérico")}
${note(24, 624, "Redirección según rol")}
`);

const registroD = `<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="800" viewBox="0 0 1280 800" font-family="Segoe UI, Arial, sans-serif">
${rect(0, 0, 1280, 800, { fill: C.bg, stroke: C.bg, rx: 0 })}
${rect(430, 120, 420, 520, { rx: 14 })}
${txt(640, 165, "Crear cuenta", { size: 20, weight: 700, anchor: "middle" })}
${txt(640, 188, "Rol por defecto: Estudiante", { size: 12, color: C.muted, anchor: "middle" })}
${field(470, 230, 340, "Nombre completo", "Nombres y apellidos")}
${field(470, 300, 340, "Correo institucional", "usuario@universidad.edu.pe")}
${field(470, 370, 340, "Contraseña", "Mínimo 8 caracteres")}
${field(470, 440, 340, "Confirmar contraseña", "Repite la contraseña")}
${btn(470, 505, 340, "Crear cuenta")}
${txt(640, 575, "¿Ya tienes cuenta? Inicia sesión", { size: 12.5, color: C.primary, weight: 600, anchor: "middle" })}
${note(900, 250, "Correo duplicado → validación")}
${note(900, 274, "Contraseña débil → validación")}
${note(900, 298, "Campos incompletos → mensaje")}
</svg>`;
const registroM = mobile("Crear cuenta", `
${rect(24, 110, 342, 560, { rx: 14 })}
${field(44, 150, 302, "Nombre completo", "Nombres y apellidos")}
${field(44, 222, 302, "Correo institucional", "usuario@universidad.edu.pe")}
${field(44, 294, 302, "Contraseña", "Mínimo 8 caracteres")}
${field(44, 366, 302, "Confirmar contraseña", "Repite la contraseña")}
${btn(44, 438, 302, "Crear cuenta")}
${txt(195, 520, "¿Ya tienes cuenta? Inicia sesión", { size: 12, color: C.primary, weight: 600, anchor: "middle" })}
${note(24, 700, "Correo duplicado y contraseña débil: validación")}
`);

const nuevaD = shell("Nueva solicitud", "Estudiante", "Nueva solicitud", `
${rect(244, 96, 700, 640, { rx: 12 })}
${txt(268, 132, "Datos de la solicitud", { size: 16, weight: 700 })}
${field(268, 186, 320, "Categoría", "Mantenimiento ▾")}
${field(608, 186, 312, "Prioridad", "Alta ▾")}
${label(268, 256, "Descripción")}${rect(268, 266, 652, 120)}${txt(280, 290, "Describe el problema con detalle…", { size: 12, color: C.muted })}
${field(268, 416, 420, "Ubicación", "Pabellón B, Laboratorio 204")}
${label(268, 486, "Evidencias (opcional)")}${rect(268, 496, 652, 90, { dash: "6 4", fill: C.soft })}
${txt(594, 546, "+ Arrastra archivos o haz clic (JPG, PNG, PDF · máx. 5 MB)", { size: 12, color: C.muted, anchor: "middle" })}
${btn(268, 620, 220, "Registrar solicitud")}
${rect(968, 96, 288, 250, { rx: 12 })}
${txt(988, 128, "Validaciones", { size: 15, weight: 700 })}
${txt(988, 158, "• Campos obligatorios completos", { size: 12.5, color: C.muted })}
${txt(988, 184, "• Categoría existente y activa", { size: 12.5, color: C.muted })}
${txt(988, 210, "• Formatos y tamaño permitidos", { size: 12.5, color: C.muted })}
${txt(988, 236, "• Código único generado", { size: 12.5, color: C.muted })}
${txt(988, 262, "• Estado inicial: Registrada", { size: 12.5, color: C.muted })}
`, ["Código único SOL-2026-XXXX", "El estudiante ve solo sus solicitudes"]);
const nuevaM = mobile("Nueva solicitud", `
${field(24, 130, 342, "Categoría", "Mantenimiento ▾")}
${field(24, 200, 342, "Prioridad", "Alta ▾")}
${label(24, 270, "Descripción")}${rect(24, 280, 342, 110)}${txt(36, 302, "Describe el problema…", { size: 12, color: C.muted })}
${field(24, 420, 342, "Ubicación", "Pabellón B, Lab. 204")}
${rect(24, 490, 342, 80, { dash: "6 4", fill: C.soft })}${txt(195, 534, "+ Adjuntar evidencias", { size: 12, color: C.muted, anchor: "middle" })}
${btn(24, 600, 342, "Registrar solicitud")}
${note(24, 700, "Validaciones de campos y archivos")}
`);

const listadoRows = [
  ["SOL-2026-0001", "Soporte informático", "No enciende PC del laboratorio", "Registrada", C.slate, "Alta", C.warning, "01/10/2026"],
  ["SOL-2026-0002", "Mantenimiento", "Fuga de agua en el baño", "En evaluación", C.warning, "Media", C.warning, "30/09/2026"],
  ["SOL-2026-0003", "Infraestructura", "Luminarias fundidas en el aula 305", "Asignada", C.violet, "Media", C.warning, "29/09/2026"],
  ["SOL-2026-0004", "Soporte informático", "Proyector sin señal en el aula 210", "En atención", C.primary, "Alta", C.warning, "28/09/2026"],
  ["SOL-2026-0005", "Administrativo", "Constancia de matrícula pendiente", "Resuelta", C.success, "Baja", C.success, "25/09/2026"]
];
const tabla = (x, y, w, cols, rows, rowH = 56) => {
  const hdr = cols.map((c, i) => txt(x + c.dx, y + 26, c.t, { size: 11.5, weight: 700, color: C.muted })).join("");
  const body = rows.map((r, ri) => {
    const ry = y + 44 + ri * rowH;
    return vline(x, ry, x + w, ry) + r.cells.map((c) => c(x, ry, rowH)).join("");
  }).join("");
  return rect(x, y, w, 44 + rows.length * rowH, { rx: 12 }) + hdr + body;
};
const listadoD = shell("Mis solicitudes", "Estudiante", "Mis solicitudes", `
${btn(1050, 76, 190, "+ Nueva solicitud", true, 36)}
${rect(244, 124, 1012, 56, { rx: 12 })}
${field(268, 136, 150, "", "Estado ▾", 32)}${field(428, 136, 150, "", "Categoría ▾", 32)}${field(588, 136, 150, "", "Prioridad ▾", 32)}
${rect(748, 130, 300, 32)}${txt(760, 151, "Buscar por código o descripción…", { size: 12, color: C.muted })}
${btn(1058, 130, 120, "Filtrar", false, 32)}
${tabla(244, 196, 1012,
  [{ t: "Código", dx: 20 }, { t: "Categoría", dx: 160 }, { t: "Descripción", dx: 330 }, { t: "Estado", dx: 610 }, { t: "Prioridad", dx: 730 }, { t: "Fecha", dx: 840 }],
  listadoRows.map((r) => ({ cells: [
    (x, y) => txt(x + 20, y + 33, r[0], { size: 12.5, weight: 700, color: C.primary }),
    (x, y) => txt(x + 160, y + 33, r[1], { size: 12.5 }),
    (x, y) => txt(x + 330, y + 33, r[2], { size: 12.5 }),
    (x, y) => badge(x + 610, y + 17, r[3], r[4]),
    (x, y) => badge(x + 730, y + 17, r[5], r[6]),
    (x, y) => txt(x + 840, y + 33, r[7], { size: 12.5, color: C.muted })
  ] })), 56)}
`, ["Filtros por estado, categoría, prioridad y búsqueda", "El estudiante solo ve sus solicitudes"]);
const listadoM = mobile("Mis solicitudes", `
${rect(24, 110, 260, 36)}${txt(36, 133, "Buscar por código…", { size: 12, color: C.muted })}
${btn(296, 110, 70, "Filtrar", false, 36)}
${[["SOL-2026-0004", "En atención", C.primary, "Alta", "28/09/2026"], ["SOL-2026-0003", "Asignada", C.violet, "Media", "29/09/2026"], ["SOL-2026-0001", "Registrada", C.slate, "Alta", "01/10/2026"]].map((r, i) => {
  const y = 170 + i * 120;
  return rect(24, y, 342, 100, { rx: 12 }) + txt(40, y + 30, r[0], { size: 13, weight: 700, color: C.primary }) +
    badge(40, y + 44, r[1], r[2]) + badge(150, y + 44, r[3], C.warning) + txt(326, y + 30, r[4], { size: 11, color: C.muted, anchor: "end" }) +
    txt(40, y + 86, "Ver detalle →", { size: 12, color: C.primary, weight: 600 });
}).join("")}
${note(24, 560, "Lista en tarjetas para móvil")}
`);

const detalleD = shell("SOL-2026-0003", "Supervisor", "Mis solicitudes", `
${badge(420, 26, "En atención", C.primary)}
${rect(244, 96, 660, 640, { rx: 12 })}
${txt(268, 132, "Datos de la solicitud", { size: 16, weight: 700 })}
${label(268, 166, "Categoría")}${txt(268, 186, "Infraestructura", { size: 13 })}
${label(468, 166, "Ubicación")}${txt(468, 186, "Pabellón C, aula 305", { size: 13 })}
${label(668, 166, "Prioridad")}${badge(668, 172, "Media", C.warning)}
${label(268, 222, "Responsable")}${txt(268, 242, "Carla Ríos (Técnico)", { size: 13 })}
${label(468, 222, "Registrada")}${txt(468, 242, "29/09/2026 09:12", { size: 13 })}
${label(668, 222, "Vencimiento")}${txt(668, 242, "06/10/2026", { size: 13 })}
${vline(268, 274, 880, 274)}
${txt(268, 306, "Historial de estados", { size: 16, weight: 700 })}
${[["Registrada", "29/09 09:12 · Sistema"], ["En evaluación", "29/09 11:40 · L. Guevara"], ["Asignada", "30/09 08:05 · L. Guevara"], ["En atención", "01/10 10:15 · C. Ríos"], ["Resuelta", "pendiente"], ["Cerrada", "pendiente"]].map((s, i) => {
  const y = 344 + i * 58; const done = i < 4;
  return `<circle cx="284" cy="${y}" r="9" fill="${done ? C.success : C.card}" stroke="${done ? C.success : C.border}" stroke-width="2"/>` +
    (i < 5 ? vline(284, y + 10, 284, y + 48, done ? C.success : C.line) : "") +
    txt(312, y + 5, s[0], { size: 13.5, weight: done ? 700 : 500, color: done ? C.text : C.muted }) +
    txt(312, y + 22, s[1], { size: 11.5, color: C.muted });
}).join("")}
${rect(924, 96, 332, 268, { rx: 12 })}
${txt(944, 128, "Acciones", { size: 15, weight: 700 })}
${label(944, 152, "Cambiar estado")}${field(944, 158, 292, "", "En atención ▾", 32)}
${btn(944, 204, 140, "Actualizar", true, 32)}
${label(944, 262, "Asignar técnico")}${field(944, 268, 292, "", "Carla Ríos ▾", 32)}
${btn(944, 314, 140, "Asignar", false, 32)}
${rect(924, 384, 332, 240, { rx: 12 })}
${txt(944, 416, "Comentarios", { size: 15, weight: 700 })}
${rect(944, 430, 292, 52, { fill: C.soft })}${txt(956, 452, "C. Ríos: Se revisó el tablero…", { size: 11.5 })}
${rect(944, 490, 292, 52, { fill: C.soft })}${txt(956, 512, "L. Guevara: Priorizar esta semana.", { size: 11.5 })}
${rect(944, 552, 292, 36)}${txt(956, 575, "Escribe un comentario…", { size: 11.5, color: C.muted })}
${btn(944, 596, 120, "Comentar", true, 30)}
${rect(924, 644, 332, 92, { rx: 12 })}
${txt(944, 674, "Evidencias", { size: 15, weight: 700 })}
${rect(944, 688, 130, 32, { rx: 8, fill: C.soft })}${txt(959, 709, "foto-aula.png", { size: 11 })}
${rect(1084, 688, 130, 32, { rx: 8, fill: C.soft })}${txt(1099, 709, "reporte.pdf", { size: 11 })}
`, ["Solo Técnico/Supervisor actualizan estado", "Transiciones inválidas bloqueadas", "Solicitud cerrada: solo lectura"]);
const detalleM = mobile("SOL-2026-0003", `
${badge(24, 106, "En atención", C.primary)}${badge(130, 106, "Media", C.warning)}
${rect(24, 150, 342, 170, { rx: 12 })}
${label(40, 180, "Categoría")}${txt(40, 198, "Infraestructura", { size: 12.5 })}
${label(200, 180, "Ubicación")}${txt(200, 198, "Aula 305", { size: 12.5 })}
${label(40, 228, "Responsable")}${txt(40, 246, "Carla Ríos", { size: 12.5 })}
${label(200, 228, "Registrada")}${txt(200, 246, "29/09/2026", { size: 12.5 })}
${txt(40, 290, "Historial", { size: 14, weight: 700 })}
${[["Registrada", true], ["En evaluación", true], ["Asignada", true], ["En atención", true], ["Resuelta", false], ["Cerrada", false]].map((s, i) => {
  const y = 330 + i * 36;
  return `<circle cx="40" cy="${y}" r="7" fill="${s[1] ? C.success : C.card}" stroke="${s[1] ? C.success : C.border}" stroke-width="2"/>` +
    txt(60, y + 4, s[0], { size: 12, weight: s[1] ? 700 : 500, color: s[1] ? C.text : C.muted });
}).join("")}
${rect(24, 570, 342, 36)}${txt(36, 593, "Escribe un comentario…", { size: 11.5, color: C.muted })}
${btn(24, 620, 342, "Comentar")}
${note(24, 700, "Timeline compacto y acciones por rol")}
`);

const dashboardD = shell("Dashboard", "Supervisor", "Dashboard", `
${rect(880, 76, 180, 36)}${txt(892, 99, "01/09 – 30/09/2026", { size: 12 })}
${btn(1070, 76, 90, "Aplicar", false, 36)}
${[["Registradas", "128", C.primary], ["Pendientes", "34", C.warning], ["Atendidas", "94", C.success], ["% Resueltas", "73%", C.violet]].map((k, i) => {
  const x = 244 + i * 260;
  return rect(x, 124, 232, 110, { rx: 12 }) + txt(x + 20, 156, k[0], { size: 12.5, color: C.muted, weight: 600 }) +
    txt(x + 20, 196, k[1], { size: 30, weight: 700, color: k[2] }) + txt(x + 20, 218, "vs. periodo anterior", { size: 10.5, color: C.muted });
}).join("")}
${rect(244, 254, 496, 260, { rx: 12 })}
${txt(268, 286, "Solicitudes por categoría", { size: 15, weight: 700 })}
${[["Soporte", 42], ["Mantenimiento", 31], ["Infraestructura", 27], ["Administrativo", 18], ["Reservas", 10]].map((r, i) => {
  const y = 316 + i * 34;
  return txt(268, y + 12, r[0], { size: 12 }) + barH(430, y, 220, r[1], 42);
}).join("")}
${rect(756, 254, 500, 260, { rx: 12 })}
${txt(780, 286, "Solicitudes por prioridad", { size: 15, weight: 700 })}
${[["Baja", 22, C.success], ["Media", 48, C.warning], ["Alta", 41, C.accent], ["Crítica", 17, C.danger]].map((r, i) => {
  const y = 320 + i * 42;
  return txt(780, y + 12, r[0], { size: 12 }) + barH(880, y, 280, r[1], 48, r[2]);
}).join("")}
${rect(244, 534, 496, 200, { rx: 12 })}
${txt(268, 566, "Solicitudes por responsable", { size: 15, weight: 700 })}
${[["C. Ríos", 38], ["L. Quispe", 29], ["M. Torres", 27]].map((r, i) => {
  const y = 594 + i * 40;
  return txt(268, y + 12, r[0], { size: 12 }) + barH(430, y, 220, r[1], 38);
}).join("")}
${rect(756, 534, 500, 200, { rx: 12 })}
${txt(780, 566, "Tiempo y cumplimiento", { size: 15, weight: 700 })}
${txt(780, 602, "Tiempo promedio de atención: 2.4 días", { size: 13 })}
${txt(780, 630, "Porcentaje de resueltas: 73%", { size: 13 })}
${txt(780, 658, "Solicitudes vencidas: 6", { size: 13, color: C.danger, weight: 700 })}
${txt(780, 692, "SLA: Crítica 1 · Alta 2 · Media 5 · Baja 10 días", { size: 11, color: C.muted })}
`, ["Solo Supervisor y Administrador", "Refresco al consultar"]);
const dashboardM = mobile("Dashboard", `
${[["Registradas", "128", C.primary], ["Pendientes", "34", C.warning], ["Atendidas", "94", C.success], ["% Resueltas", "73%", C.violet]].map((k, i) => {
  const x = 24 + (i % 2) * 176, y = 110 + Math.floor(i / 2) * 100;
  return rect(x, y, 166, 88, { rx: 12 }) + txt(x + 14, y + 28, k[0], { size: 11, color: C.muted, weight: 600 }) + txt(x + 14, y + 64, k[1], { size: 24, weight: 700, color: k[2] });
}).join("")}
${rect(24, 330, 342, 240, { rx: 12 })}
${txt(44, 362, "Por categoría", { size: 14, weight: 700 })}
${[["Soporte", 42], ["Mantenimiento", 31], ["Infraestructura", 27]].map((r, i) => {
  const y = 390 + i * 40;
  return txt(44, y + 12, r[0], { size: 11.5 }) + barH(160, y, 150, r[1], 42);
}).join("")}
${txt(44, 540, "Tiempo promedio: 2.4 días · Vencidas: 6", { size: 11, color: C.muted })}
${note(24, 620, "Solo Supervisor/Administrador")}
`);

const catalogosD = shell("Administración de catálogos", "Administrador", "Administración", `
${btn(1050, 76, 190, "+ Nuevo", true, 36)}
${[["Categorías", true], ["Prioridades", false], ["Estados", false], ["Áreas", false]].map((t, i) => {
  const x = 244 + i * 150;
  return (t[1] ? rect(x, 124, 140, 36, { fill: C.primarySoft, stroke: C.primarySoft, rx: 8 }) : "") +
    txt(x + 70, 147, t[0], { size: 13, weight: t[1] ? 700 : 500, color: t[1] ? C.primary : C.muted, anchor: "middle" });
}).join("")}
${tabla(244, 180, 1012,
  [{ t: "Nombre", dx: 20 }, { t: "Área responsable", dx: 320 }, { t: "Estado", dx: 560 }, { t: "Acciones", dx: 720 }],
  [["Mantenimiento", "Infraestructura", "Activa", C.success], ["Soporte informático", "TI", "Activa", C.success], ["Infraestructura", "Infraestructura", "Activa", C.success], ["Administrativo", "Secretaría", "Activa", C.success], ["Reservas de ambientes", "Servicios", "Inactiva", C.slate]].map((r) => ({ cells: [
    (x, y) => txt(x + 20, y + 33, r[0], { size: 12.5, weight: 600 }),
    (x, y) => txt(x + 320, y + 33, r[1], { size: 12.5, color: C.muted }),
    (x, y) => badge(x + 560, y + 17, r[2], r[3]),
    (x, y) => txt(x + 720, y + 33, "Editar · Desactivar", { size: 12, color: C.primary, weight: 600 })
  ] })), 56)}
`, ["Nombre único por catálogo", "No se elimina si está en uso: se desactiva"]);
const catalogosM = mobile("Catálogos", `
${[["Categorías", true], ["Prioridades", false], ["Estados", false]].map((t, i) => {
  const x = 24 + i * 116;
  return (t[1] ? rect(x, 106, 108, 32, { fill: C.primarySoft, stroke: C.primarySoft, rx: 8 }) : "") +
    txt(x + 54, 127, t[0], { size: 11.5, weight: t[1] ? 700 : 500, color: t[1] ? C.primary : C.muted, anchor: "middle" });
}).join("")}
${[["Mantenimiento", "Activa", C.success], ["Soporte informático", "Activa", C.success], ["Infraestructura", "Activa", C.success], ["Reservas", "Inactiva", C.slate]].map((r, i) => {
  const y = 160 + i * 76;
  return rect(24, y, 342, 64, { rx: 10 }) + txt(40, y + 26, r[0], { size: 12.5, weight: 600 }) + badge(40, y + 34, r[1], r[2]) + txt(350, y + 26, "Editar", { size: 11.5, color: C.primary, anchor: "end" });
}).join("")}
${note(24, 520, "No se elimina si está en uso")}
`);

const usuariosD = shell("Usuarios y roles", "Administrador", "Usuarios", `
${btn(1000, 76, 240, "+ Nuevo usuario", true, 36)}
${field(244, 130, 200, "", "Filtrar por rol ▾", 32)}
${tabla(244, 180, 1012,
  [{ t: "Nombre", dx: 20 }, { t: "Correo", dx: 280 }, { t: "Rol", dx: 560 }, { t: "Estado", dx: 700 }, { t: "Acciones", dx: 840 }],
  [["Ana Torres", "atorres@universidad.edu.pe", "Estudiante", "Activo", C.success], ["Luis Guevara", "lguevara@universidad.edu.pe", "Supervisor", "Activo", C.success], ["Carla Ríos", "crios@universidad.edu.pe", "Técnico", "Activo", C.success], ["Jorge Salas", "jsalas@universidad.edu.pe", "Administrador", "Activo", C.success], ["María León", "mleon@universidad.edu.pe", "Estudiante", "Inactivo", C.slate]].map((r) => ({ cells: [
    (x, y) => txt(x + 20, y + 33, r[0], { size: 12.5, weight: 600 }),
    (x, y) => txt(x + 280, y + 33, r[1], { size: 12, color: C.muted }),
    (x, y) => txt(x + 560, y + 33, r[2], { size: 12.5 }),
    (x, y) => badge(x + 700, y + 17, r[3], r[4]),
    (x, y) => txt(x + 840, y + 33, "Editar · Desactivar", { size: 12, color: C.primary, weight: 600 })
  ] })), 56)}
`, ["Alta con correo único", "Roles: Estudiante/Técnico/Supervisor/Administrador"]);
const usuariosM = mobile("Usuarios y roles", `
${btn(24, 106, 342, "+ Nuevo usuario", true, 36)}
${[["Ana Torres", "Estudiante", C.primary], ["Luis Guevara", "Supervisor", C.violet], ["Carla Ríos", "Técnico", C.success], ["Jorge Salas", "Administrador", C.danger]].map((r, i) => {
  const y = 160 + i * 76;
  return rect(24, y, 342, 64, { rx: 10 }) + txt(40, y + 26, r[0], { size: 12.5, weight: 600 }) + badge(40, y + 34, r[1], r[2]) + txt(350, y + 26, "Editar", { size: 11.5, color: C.primary, anchor: "end" });
}).join("")}
${note(24, 500, "Correo único y roles del sistema")}
`);

const screens = [
  ["01-login", loginD, loginM], ["02-registro", registroD, registroM],
  ["03-nueva-solicitud", nuevaD, nuevaM], ["04-listado", listadoD, listadoM],
  ["05-detalle", detalleD, detalleM], ["06-dashboard", dashboardD, dashboardM],
  ["07-catalogos", catalogosD, catalogosM], ["08-usuarios-roles", usuariosD, usuariosM]
];
let count = 0;
for (const [name, d, m] of screens) {
  writeFileSync(`${OUT}/${name}-desktop.svg`, d);
  writeFileSync(`${OUT}/${name}-mobile.svg`, m);
  count += 2;
}
console.log(`Generados ${count} SVG en ${OUT}`);
