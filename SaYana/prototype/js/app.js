const TRANSICIONES = {
  "Registrada": ["En evaluación"],
  "En evaluación": ["Asignada"],
  "Asignada": ["En atención"],
  "En atención": ["Resuelta"],
  "Resuelta": ["Cerrada"],
  "Cerrada": []
};
const SLA = { "Crítica": 1, "Alta": 2, "Media": 5, "Baja": 10 };
const state = { filtros: { estado: "", categoria: "", prioridad: "", q: "" }, tab: "categorias", msg: "" };

const esc = (s) => String(s ?? "").replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
const badge = (v, cls) => `<span class="badge ${cls || String(v).replaceAll(" ", "-")}">${esc(v)}</span>`;
const getSession = () => { try { return JSON.parse(localStorage.getItem("tcw_session")); } catch { return null; } };
const setSession = (s) => { s ? localStorage.setItem("tcw_session", JSON.stringify(s)) : localStorage.removeItem("tcw_session"); };

async function catalogo() {
  const [categorias, prioridades, estados, areas, usuarios, solicitudes] = await Promise.all([
    apiGet("/categorias"), apiGet("/prioridades"), apiGet("/estados"), apiGet("/areas"), apiGet("/usuarios"), apiGet("/solicitudes")
  ]);
  return { categorias, prioridades, estados, areas, usuarios, solicitudes };
}
const catNombre = (c, id) => (c.categorias.find((x) => x.id === id) || {}).nombre || "—";
const priNombre = (c, id) => (c.prioridades.find((x) => x.id === id) || {}).nombre || "—";
const usrNombre = (c, id) => (c.usuarios.find((x) => x.id === id) || {}).nombre || "Sin asignar";

function menu(rol) {
  if (rol === "Estudiante") return [{ l: "Mis solicitudes", h: "#/solicitudes" }, { l: "Nueva solicitud", h: "#/nueva" }];
  if (rol === "Técnico") return [{ l: "Bandeja de atención", h: "#/solicitudes" }];
  if (rol === "Supervisor") return [{ l: "Gestión de solicitudes", h: "#/solicitudes" }, { l: "Dashboard", h: "#/dashboard" }];
  return [{ l: "Dashboard", h: "#/dashboard" }, { l: "Solicitudes", h: "#/solicitudes" }, { l: "Usuarios", h: "#/usuarios" }, { l: "Catálogos", h: "#/catalogos" }];
}
function shell(content) {
  const s = getSession();
  const items = menu(s.rol);
  const hash = location.hash;
  return `<div class="topbar"><div class="logo">TCW</div><div class="brand">Servicios Universitarios <small>prototipo Fase I</small></div>
    <div class="user-chip">${esc(s.nombre)} · ${esc(s.rol)} <button class="link" id="logout">Salir</button></div></div>
  <div class="layout"><nav class="sidebar">${items.map((i) => `<a href="${i.h}" class="${hash.startsWith(i.h) ? "active" : ""}">${i.l}</a>`).join("")}</nav>
  <main class="main">${content}</main></div>`;
}
const notas = (arr) => `<p class="notes">${arr.map((n) => "* " + esc(n)).join("<br/>")}</p>`;

function viewLogin() {
  return `<div class="auth-wrap"><div class="auth-card">
    <h1>Iniciar sesión</h1>
    <p style="text-align:center;color:var(--muted);font-size:13px">Sistema de Servicios Universitarios</p>
    <label>Correo institucional</label><input id="email" type="email" placeholder="usuario@tcw.edu" />
    <label>Contraseña</label><input id="password" type="password" placeholder="••••••••" />
    <p class="error" id="error"></p>
    <button id="entrar" style="width:100%">Ingresar</button>
    <p style="text-align:center;font-size:13px;margin-top:14px">¿No tienes cuenta? <a href="#/registro">Regístrate</a></p>
    <p style="font-size:12px;color:var(--muted)">Demo: estudiante@tcw.edu · tecnico@tcw.edu · supervisor@tcw.edu · admin@tcw.edu (password 12345678)</p>
  </div></div>`;
}
function viewRegistro() {
  return `<div class="auth-wrap"><div class="auth-card">
    <h1>Crear cuenta</h1>
    <p style="text-align:center;color:var(--muted);font-size:13px">Rol por defecto: Estudiante</p>
    <label>Nombre completo</label><input id="nombre" placeholder="Nombres y apellidos" />
    <label>Correo institucional</label><input id="email" type="email" placeholder="usuario@tcw.edu" />
    <label>Contraseña</label><input id="password" type="password" placeholder="Mínimo 8 caracteres" />
    <label>Confirmar contraseña</label><input id="password2" type="password" placeholder="Repite la contraseña" />
    <p class="error" id="error"></p>
    <button id="crear" style="width:100%">Crear cuenta</button>
    <p style="text-align:center;font-size:13px;margin-top:14px">¿Ya tienes cuenta? <a href="#/login">Inicia sesión</a></p>
  </div></div>`;
}
const emailOk = (v) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v);

function visibles(c, s) {
  if (s.rol === "Estudiante") return c.solicitudes.filter((x) => x.usuarioId === s.id);
  if (s.rol === "Técnico") return c.solicitudes.filter((x) => x.responsableId === s.id);
  return c.solicitudes;
}
function filtrar(list, f) {
  return list.filter((x) =>
    (!f.estado || x.estado === f.estado) &&
    (!f.categoria || x.categoriaId === Number(f.categoria)) &&
    (!f.prioridad || x.prioridadId === Number(f.prioridad)) &&
    (!f.q || (x.codigo + " " + x.descripcion).toLowerCase().includes(f.q.toLowerCase())));
}
function viewListado(c) {
  const s = getSession();
  const list = filtrar(visibles(c, s), state.filtros);
  return `<h1>${s.rol === "Estudiante" ? "Mis solicitudes" : "Gestión de solicitudes"}</h1>
  ${s.rol === "Estudiante" ? `<p style="text-align:right;margin-top:-44px"><a href="#/nueva"><button>+ Nueva solicitud</button></a></p>` : ""}
  <div class="card"><div class="row">
    <select id="f-estado"><option value="">Estado (todos)</option>${c.estados.map((e) => `<option value="${esc(e.nombre)}" ${state.filtros.estado === e.nombre ? "selected" : ""}>${esc(e.nombre)}</option>`).join("")}</select>
    <select id="f-categoria"><option value="">Categoría (todas)</option>${c.categorias.map((x) => `<option value="${x.id}" ${String(state.filtros.categoria) === String(x.id) ? "selected" : ""}>${esc(x.nombre)}</option>`).join("")}</select>
    <select id="f-prioridad"><option value="">Prioridad (todas)</option>${c.prioridades.map((x) => `<option value="${x.id}" ${String(state.filtros.prioridad) === String(x.id) ? "selected" : ""}>${esc(x.nombre)}</option>`).join("")}</select>
    <input id="f-q" placeholder="Buscar por código o descripción…" value="${esc(state.filtros.q)}" />
    <button class="fit" id="filtrar">Filtrar</button>
  </div></div>
  <div class="card"><table><thead><tr><th>Código</th><th>Categoría</th><th>Descripción</th><th>Estado</th><th>Prioridad</th><th>Fecha</th><th></th></tr></thead>
  <tbody>${list.length ? list.map((x) => `<tr>
    <td><a href="#/detalle/${x.codigo}">${esc(x.codigo)}</a></td>
    <td>${esc(catNombre(c, x.categoriaId))}</td><td>${esc(x.descripcion)}</td>
    <td>${badge(x.estado)}</td><td>${badge(priNombre(c, x.prioridadId))}</td><td>${esc(x.fechaRegistro)}</td>
    <td><a href="#/detalle/${x.codigo}">Ver detalle</a></td></tr>`).join("") : `<tr><td colspan="7">Sin solicitudes para los filtros seleccionados.</td></tr>`}</tbody></table></div>
  ${notas(["Filtros por estado, categoría, prioridad y búsqueda", s.rol === "Estudiante" ? "El estudiante solo ve sus solicitudes" : "El técnico ve solo lo asignado"])}`;
}
function viewNueva(c) {
  return `<h1>Nueva solicitud</h1><div class="grid cols-2">
  <div class="card"><h2>Datos de la solicitud</h2>
    <div class="row"><div><label>Categoría</label><select id="categoria">${c.categorias.filter((x) => x.activa).map((x) => `<option value="${x.id}">${esc(x.nombre)}</option>`).join("")}</select></div>
    <div><label>Prioridad</label><select id="prioridad">${c.prioridades.map((x) => `<option value="${x.id}">${esc(x.nombre)}</option>`).join("")}</select></div></div>
    <label>Descripción</label><textarea id="descripcion" placeholder="Describe el problema con detalle…"></textarea>
    <label>Ubicación</label><input id="ubicacion" placeholder="Pabellón, aula o área" />
    <label>Evidencias (opcional)</label><input id="evidencia" type="file" />
    <p class="error" id="error"></p><p class="ok" id="ok"></p>
    <button id="registrar">Registrar solicitud</button>
  </div>
  <div class="card"><h2>Validaciones</h2><ul style="color:var(--muted);font-size:13px">
    <li>Campos obligatorios completos</li><li>Categoría existente y activa</li><li>Formatos y tamaño permitidos</li>
    <li>Código único generado</li><li>Estado inicial: Registrada</li></ul>
    ${notas(["Código único SOL-2026-XXXX", "El estudiante ve solo sus solicitudes"])}</div></div>`;
}
function viewDetalle(c, codigo) {
  const s = getSession();
  const x = c.solicitudes.find((r) => r.codigo === codigo);
  if (!x) return `<h1>Solicitud no encontrada</h1>`;
  const puedeGestionar = ["Técnico", "Supervisor", "Administrador"].includes(s.rol);
  const siguientes = TRANSICIONES[x.estado] || [];
  const tecnicos = c.usuarios.filter((u) => u.rol === "Técnico" && u.activo);
  return `<h1>${esc(x.codigo)} ${badge(x.estado)} ${badge(priNombre(c, x.prioridadId))}</h1>
  <p style="margin-top:-10px"><a href="#/solicitudes">← Volver</a></p>
  <div class="grid cols-2"><div>
    <div class="card"><h2>Datos</h2><div class="row">
      <div><label>Categoría</label>${esc(catNombre(c, x.categoriaId))}</div>
      <div><label>Ubicación</label>${esc(x.ubicacion)}</div>
      <div><label>Responsable</label>${esc(usrNombre(c, x.responsableId))}</div>
      <div><label>Registrada</label>${esc(x.fechaRegistro)}</div></div>
      <label>Descripción</label><p>${esc(x.descripcion)}</p>
      <label>Evidencias</label><p>${x.evidencias.length ? x.evidencias.map((e) => `<span class="chip">${esc(e.nombre)}</span>`).join("") : "Sin evidencias"}</p></div>
    <div class="card"><h2>Historial de estados</h2><ul class="timeline">
      ${x.historial.map((h) => `<li class="done"><div class="t">${esc(h.estado)}</div><div class="d">${esc(h.fecha)} · ${esc(h.usuario)}</div></li>`).join("")}
      ${(TRANSICIONES[x.estado] || []).length ? `<li><div class="t" style="color:var(--muted)">${esc(TRANSICIONES[x.estado][0])}</div><div class="d">pendiente</div></li>` : ""}
    </ul></div></div>
  <div>
    ${puedeGestionar ? `<div class="card"><h2>Acciones</h2>
      ${siguientes.length ? `<label>Cambiar estado</label><div class="row"><select id="nuevo-estado" class="fit">${siguientes.map((e) => `<option>${esc(e)}</option>`).join("")}</select><button class="fit" id="cambiar">Actualizar</button></div>` : `<p style="color:var(--muted);font-size:13px">Sin transiciones disponibles.</p>`}
      ${x.estado !== "Cerrada" ? `<label>Asignar técnico</label><div class="row"><select id="tecnico" class="fit">${tecnicos.map((t) => `<option value="${t.id}" ${x.responsableId === t.id ? "selected" : ""}>${esc(t.nombre)}</option>`).join("")}</select><button class="fit secondary" id="asignar">Asignar</button></div>` : ""}
      ${x.estado === "Resuelta" ? `<div style="margin-top:12px"><button id="cerrar" class="secondary">Cerrar solicitud</button></div>` : ""}
      <p class="error" id="error-accion"></p><p class="ok" id="ok-accion"></p></div>` : ""}
    <div class="card"><h2>Comentarios</h2>
      ${x.comentarios.length ? x.comentarios.map((cm) => `<div class="comment"><b>${esc(cm.autor)} · ${esc(cm.fecha)}</b>${esc(cm.texto)}</div>`).join("") : `<p style="color:var(--muted);font-size:13px">Sin comentarios.</p>`}
      ${x.estado !== "Cerrada" ? `<textarea id="comentario" placeholder="Escribe un comentario…"></textarea><button id="comentar">Comentar</button>` : `<p style="color:var(--muted);font-size:13px">Solicitud cerrada: solo lectura.</p>`}
      <p class="error" id="error-comentario"></p></div>
  </div></div>
  ${notas(["Transiciones inválidas bloqueadas", "Solicitud cerrada: solo lectura"])}`;
}
function viewDashboard(c) {
  const porEstado = {}; c.solicitudes.forEach((x) => porEstado[x.estado] = (porEstado[x.estado] || 0) + 1);
  const porCat = {}; c.solicitudes.forEach((x) => { const n = catNombre(c, x.categoriaId); porCat[n] = (porCat[n] || 0) + 1; });
  const porPri = {}; c.solicitudes.forEach((x) => { const n = priNombre(c, x.prioridadId); porPri[n] = (porPri[n] || 0) + 1; });
  const resueltas = c.solicitudes.filter((x) => ["Resuelta", "Cerrada"].includes(x.estado)).length;
  const pendientes = c.solicitudes.filter((x) => !["Resuelta", "Cerrada"].includes(x.estado)).length;
  const pct = c.solicitudes.length ? Math.round((resueltas / c.solicitudes.length) * 100) : 0;
  const maxCat = Math.max(1, ...Object.values(porCat));
  const maxPri = Math.max(1, ...Object.values(porPri));
  const kpi = (l, v, color) => `<div class="card"><div class="kpi-label">${l}</div><div class="kpi-value" style="color:${color}">${v}</div><div class="kpi-label">del periodo</div></div>`;
  return `<h1>Dashboard</h1><div class="grid kpis">
    ${kpi("Registradas", c.solicitudes.length, "var(--primary)")}${kpi("Pendientes", pendientes, "var(--warning)")}${kpi("Atendidas", resueltas, "var(--success)")}${kpi("% Resueltas", pct + "%", "var(--violet)")}</div>
  <div class="grid cols-2"><div class="card"><h2>Solicitudes por categoría</h2>
    ${Object.entries(porCat).map(([n, v]) => `<div class="row" style="align-items:center;margin-bottom:8px"><span style="flex:0 0 160px;font-size:13px">${esc(n)}</span><div style="background:var(--primary);height:14px;border-radius:4px;width:${Math.round((v / maxCat) * 100)}%;flex:0 0 auto;min-width:14px"></div><b style="flex:0 0 30px">${v}</b></div>`).join("")}</div>
  <div class="card"><h2>Solicitudes por prioridad</h2>
    ${Object.entries(porPri).map(([n, v]) => `<div class="row" style="align-items:center;margin-bottom:8px"><span style="flex:0 0 160px;font-size:13px">${esc(n)}</span><div style="background:var(--accent);height:14px;border-radius:4px;width:${Math.round((v / maxPri) * 100)}%;flex:0 0 auto;min-width:14px"></div><b style="flex:0 0 30px">${v}</b></div>`).join("")}</div></div>
  ${notas(["Solo Supervisor y Administrador", "Refresco al consultar"])}`;
}
function viewUsuarios(c) {
  return `<h1>Usuarios y roles</h1>
  <div class="card"><h2>Nuevo usuario</h2><div class="row">
    <input id="u-nombre" placeholder="Nombre completo" /><input id="u-email" placeholder="correo@tcw.edu" />
    <select id="u-rol">${["Estudiante", "Técnico", "Supervisor", "Administrador"].map((r) => `<option>${r}</option>`).join("")}</select>
    <button class="fit" id="u-crear">+ Crear</button></div><p class="error" id="u-error"></p></div>
  <div class="card"><table><thead><tr><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>
    ${c.usuarios.map((u) => `<tr><td>${esc(u.nombre)}</td><td>${esc(u.email)}</td><td>${esc(u.rol)}</td>
    <td>${badge(u.activo ? "Activo" : "Inactivo", u.activo ? "Resuelta" : "Cerrada")}</td>
    <td><button class="link" data-toggle="${u.id}">${u.activo ? "Desactivar" : "Activar"}</button></td></tr>`).join("")}
  </tbody></table></div>${notas(["Alta con correo único", "Roles del sistema"])}`;
}
function viewCatalogos(c) {
  const tabs = [["categorias", "Categorías"], ["prioridades", "Prioridades"], ["estados", "Estados"], ["areas", "Áreas"]];
  const t = state.tab;
  const rows = c[t].map((x) => `<tr><td>${esc(x.nombre)}</td>${t === "categorias" ? `<td>${esc((c.areas.find((a) => a.id === x.areaId) || {}).nombre || "—")}</td>` : ""}
    <td>${badge(x.activa || x.activo || t === "estados" ? (x.activa === false ? "Inactiva" : "Activa") : "Inactiva", x.activa === false ? "Cerrada" : "Resuelta")}</td>
    <td>${t !== "estados" ? `<button class="link" data-cat="${t}" data-id="${x.id}">${x.activa ? "Desactivar" : "Activar"}</button>` : "—"}</td></tr>`).join("");
  return `<h1>Administración de catálogos</h1>
  <div class="tabs">${tabs.map(([id, l]) => `<button class="${t === id ? "active" : ""}" data-tab="${id}">${l}</button>`).join("")}</div>
  <div class="card"><h2>Nuevo registro en ${esc(t)}</h2><div class="row">
    <input id="cat-nombre" placeholder="Nombre único" />
    ${t === "categorias" ? `<select id="cat-area">${c.areas.map((a) => `<option value="${a.id}">${esc(a.nombre)}</option>`).join("")}</select>` : ""}
    <button class="fit" id="cat-crear">+ Crear</button></div><p class="error" id="cat-error"></p></div>
  <div class="card"><table><thead><tr><th>Nombre</th>${t === "categorias" ? "<th>Área responsable</th>" : ""}<th>Estado</th><th>Acciones</th></tr></thead><tbody>${rows}</tbody></table></div>
  ${notas(["Nombre único por catálogo", "No se elimina si está en uso: se desactiva"])}`;
}

function bindCommon() {
  const out = document.getElementById("logout");
  if (out) out.onclick = () => { setSession(null); location.hash = "#/login"; };
}
function bindLogin() {
  const go = async () => {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const err = document.getElementById("error");
    if (!email || !password) return void (err.textContent = "Completa todos los campos.");
    if (!emailOk(email)) return void (err.textContent = "Correo institucional inválido.");
    const usuarios = await apiGet("/usuarios");
    const u = usuarios.find((x) => x.email === email);
    if (!u || u.password !== password) return void (err.textContent = "Credenciales inválidas.");
    if (!u.activo) return void (err.textContent = "Usuario inactivo. Contacta al administrador.");
    setSession({ id: u.id, nombre: u.nombre, rol: u.rol });
    location.hash = u.rol === "Estudiante" ? "#/solicitudes" : u.rol === "Técnico" ? "#/solicitudes" : u.rol === "Supervisor" ? "#/solicitudes" : "#/dashboard";
  };
  document.getElementById("entrar").onclick = go;
  document.getElementById("password").onkeydown = (e) => { if (e.key === "Enter") go(); };
}
function bindRegistro() {
  document.getElementById("crear").onclick = async () => {
    const nombre = document.getElementById("nombre").value.trim();
    const email = document.getElementById("email").value.trim();
    const p1 = document.getElementById("password").value;
    const p2 = document.getElementById("password2").value;
    const err = document.getElementById("error");
    if (!nombre || !email || !p1 || !p2) return void (err.textContent = "Completa todos los campos.");
    if (!emailOk(email)) return void (err.textContent = "Correo institucional inválido.");
    if (p1.length < 8) return void (err.textContent = "La contraseña debe tener al menos 8 caracteres.");
    if (p1 !== p2) return void (err.textContent = "Las contraseñas no coinciden.");
    const usuarios = await apiGet("/usuarios");
    if (usuarios.some((u) => u.email === email)) return void (err.textContent = "El correo ya está registrado.");
    const nuevo = await apiPost("/usuarios", { nombre, email, password: p1, rol: "Estudiante", activo: true });
    setSession({ id: nuevo.id, nombre: nuevo.nombre, rol: nuevo.rol });
    location.hash = "#/solicitudes";
  };
}
function bindListado() {
  const apply = () => {
    state.filtros = {
      estado: document.getElementById("f-estado").value,
      categoria: document.getElementById("f-categoria").value,
      prioridad: document.getElementById("f-prioridad").value,
      q: document.getElementById("f-q").value.trim()
    };
    render();
  };
  document.getElementById("filtrar").onclick = apply;
  document.getElementById("f-q").onkeydown = (e) => { if (e.key === "Enter") apply(); };
}
function bindNueva(c) {
  document.getElementById("registrar").onclick = async () => {
    const err = document.getElementById("error"); const ok = document.getElementById("ok");
    err.textContent = ""; ok.textContent = "";
    const descripcion = document.getElementById("descripcion").value.trim();
    const ubicacion = document.getElementById("ubicacion").value.trim();
    if (!descripcion) return void (err.textContent = "La descripción es obligatoria.");
    if (!ubicacion) return void (err.textContent = "La ubicación es obligatoria.");
    const file = document.getElementById("evidencia").files[0];
    const s = getSession();
    const maxId = Math.max(0, ...c.solicitudes.map((x) => x.id));
    const codigo = "SOL-2026-" + String(maxId + 1).padStart(4, "0");
    const nueva = {
      id: maxId + 1, codigo, usuarioId: s.id,
      categoriaId: Number(document.getElementById("categoria").value),
      prioridadId: Number(document.getElementById("prioridad").value),
      estado: "Registrada", responsableId: null, descripcion, ubicacion,
      fechaRegistro: new Date().toISOString().slice(0, 10),
      historial: [{ estado: "Registrada", fecha: new Date().toLocaleString("es-PE"), usuario: s.nombre }],
      comentarios: [], evidencias: file ? [{ nombre: file.name }] : []
    };
    await apiPost("/solicitudes", nueva);
    ok.textContent = `Solicitud ${codigo} registrada con estado "Registrada".`;
    setTimeout(() => { location.hash = "#/solicitudes"; }, 900);
  };
}
function bindDetalle(c, codigo) {
  const x = c.solicitudes.find((r) => r.codigo === codigo);
  const s = getSession();
  const guardar = async (extra) => {
    await apiPut("/solicitudes/" + x.id, { ...x, ...extra });
    render();
  };
  const errA = document.getElementById("error-accion");
  const okA = document.getElementById("ok-accion");
  const cambiar = document.getElementById("cambiar");
  if (cambiar) cambiar.onclick = async () => {
    const nuevo = document.getElementById("nuevo-estado").value;
    if (!(TRANSICIONES[x.estado] || []).includes(nuevo)) return void (errA.textContent = "Transición inválida: no se permite ese salto de estado.");
    const historial = [...x.historial, { estado: nuevo, fecha: new Date().toLocaleString("es-PE"), usuario: s.nombre }];
    await guardar({ estado: nuevo, historial });
  };
  const asignar = document.getElementById("asignar");
  if (asignar) asignar.onclick = async () => {
    const responsableId = Number(document.getElementById("tecnico").value);
    const tecnico = c.usuarios.find((u) => u.id === responsableId);
    if (!tecnico || !tecnico.activo) return void (errA.textContent = "Técnico inexistente o inactivo.");
    const estado = x.estado === "En evaluación" ? "Asignada" : x.estado;
    const historial = estado !== x.estado ? [...x.historial, { estado, fecha: new Date().toLocaleString("es-PE"), usuario: s.nombre }] : x.historial;
    await guardar({ responsableId, estado, historial });
  };
  const cerrar = document.getElementById("cerrar");
  if (cerrar) cerrar.onclick = async () => {
    if (x.estado !== "Resuelta") return void (errA.textContent = "Solo se cierran solicitudes resueltas.");
    const historial = [...x.historial, { estado: "Cerrada", fecha: new Date().toLocaleString("es-PE"), usuario: s.nombre }];
    await guardar({ estado: "Cerrada", historial });
  };
  const comentar = document.getElementById("comentar");
  if (comentar) comentar.onclick = async () => {
    const texto = document.getElementById("comentario").value.trim();
    if (!texto) return void (document.getElementById("error-comentario").textContent = "El comentario no puede estar vacío.");
    const comentarios = [...x.comentarios, { autor: s.nombre, texto, fecha: new Date().toLocaleString("es-PE") }];
    await guardar({ comentarios });
  };
}
function bindUsuarios() {
  document.getElementById("u-crear").onclick = async () => {
    const nombre = document.getElementById("u-nombre").value.trim();
    const email = document.getElementById("u-email").value.trim();
    const rol = document.getElementById("u-rol").value;
    const err = document.getElementById("u-error");
    if (!nombre || !email) return void (err.textContent = "Completa nombre y correo.");
    if (!emailOk(email)) return void (err.textContent = "Correo inválido.");
    const usuarios = await apiGet("/usuarios");
    if (usuarios.some((u) => u.email === email)) return void (err.textContent = "El correo ya está registrado.");
    await apiPost("/usuarios", { nombre, email, password: "12345678", rol, activo: true });
    render();
  };
  document.querySelectorAll("[data-toggle]").forEach((b) => b.onclick = async () => {
    const id = Number(b.dataset.toggle);
    const u = await apiGet("/usuarios/" + id);
    await apiPatch("/usuarios/" + id, { activo: !u.activo });
    render();
  });
}
function bindCatalogos(c) {
  document.querySelectorAll("[data-tab]").forEach((b) => b.onclick = () => { state.tab = b.dataset.tab; render(); });
  document.getElementById("cat-crear").onclick = async () => {
    const t = state.tab;
    const nombre = document.getElementById("cat-nombre").value.trim();
    const err = document.getElementById("cat-error");
    if (!nombre) return void (err.textContent = "El nombre es obligatorio.");
    if (c[t].some((x) => x.nombre.toLowerCase() === nombre.toLowerCase())) return void (err.textContent = "Ya existe un registro con ese nombre.");
    const body = { nombre, activa: true };
    if (t === "categorias") body.areaId = Number(document.getElementById("cat-area").value);
    if (t === "prioridades") { body.orden = c.prioridades.length + 1; body.activa = true; }
    if (t === "areas") { body.activa = true; }
    await apiPost("/" + t, body);
    render();
  };
  document.querySelectorAll("[data-cat]").forEach((b) => b.onclick = async () => {
    const t = b.dataset.cat; const id = Number(b.dataset.id);
    const item = c[t].find((x) => x.id === id);
    if (!item.activa && t === "categorias") {
      const enUso = c.solicitudes.some((x) => x.categoriaId === id && !["Resuelta", "Cerrada"].includes(x.estado));
      if (enUso) { document.getElementById("cat-error").textContent = "No se puede activar/desactivar una categoría en uso."; return; }
    }
    await apiPatch("/" + t + "/" + id, { activa: !item.activa });
    render();
  });
}

async function render() {
  const app = document.getElementById("app");
  const s = getSession();
  const hash = location.hash || "#/login";
  try {
    if (!s && hash !== "#/login" && hash !== "#/registro") { location.hash = "#/login"; return; }
    if (hash === "#/login") { app.innerHTML = viewLogin(); bindLogin(); return; }
    if (hash === "#/registro") { app.innerHTML = viewRegistro(); bindRegistro(); return; }
    const c = await catalogo();
    if (hash === "#/solicitudes") { app.innerHTML = shell(viewListado(c)); bindListado(); }
    else if (hash === "#/nueva") { app.innerHTML = shell(viewNueva(c)); bindNueva(c); }
    else if (hash.startsWith("#/detalle/")) { const cod = hash.split("/")[2]; app.innerHTML = shell(viewDetalle(c, cod)); bindDetalle(c, cod); }
    else if (hash === "#/dashboard") app.innerHTML = shell(viewDashboard(c));
    else if (hash === "#/usuarios") { app.innerHTML = shell(viewUsuarios(c)); bindUsuarios(); }
    else if (hash === "#/catalogos") { app.innerHTML = shell(viewCatalogos(c)); bindCatalogos(c); }
    else { location.hash = "#/solicitudes"; return; }
    bindCommon();
  } catch (e) {
    app.innerHTML = `<div class="auth-wrap"><div class="auth-card"><h1>Error de conexión</h1><p>${esc(e.message)}</p><p>¿Está corriendo <code>json-server</code> en el puerto 3001?</p></div></div>`;
  }
}
window.addEventListener("hashchange", render);
window.addEventListener("DOMContentLoaded", render);
