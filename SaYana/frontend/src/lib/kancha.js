import { apiFetch, BASE } from './api.js'

const qs = (params = {}) => {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      query.set(key, value)
    }
  })
  const texto = query.toString()
  return texto ? `?${texto}` : ''
}

export const kanchaApi = {
  espacios: (token, params = {}) => apiFetch(`/api/kancha/espacios${qs(params)}`, { token }),
  espacio: (token, id) => apiFetch(`/api/kancha/espacios/${id}`, { token }),
  disponibilidad: (token, id, fecha) =>
    apiFetch(`/api/kancha/espacios/${id}/disponibilidad${qs({ fecha })}`, { token }),
  categorias: (token) => apiFetch('/api/kancha/categorias', { token }),
  resumen: (token) => apiFetch('/api/kancha/resumen', { token }),
  crearReserva: (token, cuerpo) => apiFetch('/api/kancha/reservas', { metodo: 'POST', cuerpo, token }),
  misReservas: (token) => apiFetch('/api/kancha/reservas', { token }),
  reserva: (token, id) => apiFetch(`/api/kancha/reservas/${id}`, { token }),
  cancelarReserva: (token, id) =>
    apiFetch(`/api/kancha/reservas/${id}/cancelar`, { metodo: 'POST', token }),
  bandejaReservas: (token, facultad) =>
    apiFetch(`/api/kancha/bandeja/reservas${qs({ facultad })}`, { token }),
  revisarReserva: (token, id, cuerpo) =>
    apiFetch(`/api/kancha/reservas/${id}/estado`, { metodo: 'PATCH', cuerpo, token }),
  crearIncidencia: (token, cuerpo) =>
    apiFetch('/api/kancha/incidencias', { metodo: 'POST', cuerpo, token }),
  subirFoto: (token, id, archivo) => {
    const datos = new FormData()
    datos.append('archivo', archivo)
    return apiFetch(`/api/kancha/incidencias/${id}/foto`, { metodo: 'POST', cuerpo: datos, token })
  },
  misIncidencias: (token) => apiFetch('/api/kancha/incidencias', { token }),
  incidencia: (token, id) => apiFetch(`/api/kancha/incidencias/${id}`, { token }),
  bandejaIncidencias: (token, facultad) =>
    apiFetch(`/api/kancha/bandeja/incidencias${qs({ facultad })}`, { token }),
  asignarIncidencia: (token, id, usuarioId) =>
    apiFetch(`/api/kancha/incidencias/${id}/asignar`, { metodo: 'PATCH', cuerpo: { usuarioId }, token }),
  revisarIncidencia: (token, id, cuerpo) =>
    apiFetch(`/api/kancha/incidencias/${id}/estado`, { metodo: 'PATCH', cuerpo, token }),
  adminEspacios: (token) => apiFetch('/api/kancha/admin/espacios', { token }),
  adminCrearEspacio: (token, cuerpo) =>
    apiFetch('/api/kancha/admin/espacios', { metodo: 'POST', cuerpo, token }),
  adminEditarEspacio: (token, id, cuerpo) =>
    apiFetch(`/api/kancha/admin/espacios/${id}`, { metodo: 'PUT', cuerpo, token }),
  adminCategorias: (token) => apiFetch('/api/kancha/admin/categorias', { token }),
  adminGuardarCategoria: (token, id, cuerpo) =>
    id
      ? apiFetch(`/api/kancha/admin/categorias/${id}`, { metodo: 'PUT', cuerpo, token })
      : apiFetch('/api/kancha/admin/categorias', { metodo: 'POST', cuerpo, token }),
}

export async function fotoIncidencia(token, id) {
  const res = await fetch(`${BASE}/api/kancha/incidencias/${id}/foto`, {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (!res.ok) {
    throw new Error('No se pudo cargar la imagen')
  }
  return URL.createObjectURL(await res.blob())
}
