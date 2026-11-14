const API_BASE = "http://localhost:3001";

async function apiGet(path) {
  const r = await fetch(API_BASE + path);
  if (!r.ok) throw new Error("GET " + path + " -> " + r.status);
  return r.json();
}
async function apiPost(path, body) {
  const r = await fetch(API_BASE + path, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  if (!r.ok) throw new Error("POST " + path + " -> " + r.status);
  return r.json();
}
async function apiPut(path, body) {
  const r = await fetch(API_BASE + path, { method: "PUT", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  if (!r.ok) throw new Error("PUT " + path + " -> " + r.status);
  return r.json();
}
async function apiPatch(path, body) {
  const r = await fetch(API_BASE + path, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  if (!r.ok) throw new Error("PATCH " + path + " -> " + r.status);
  return r.json();
}
