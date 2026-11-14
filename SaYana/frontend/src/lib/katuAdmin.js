import { apiFetch, BASE } from './api.js'

export const katuAdminApi = {
  servicios: (token) => apiFetch('/api/katu/admin/servicios', { token }),
  crearServicio: (token, cuerpo) =>
    apiFetch('/api/katu/admin/servicios', { metodo: 'POST', cuerpo, token }),
  editarServicio: (token, id, cuerpo) =>
    apiFetch(`/api/katu/admin/servicios/${id}`, { metodo: 'PUT', cuerpo, token }),
  estadoServicio: (token, id, activo) =>
    apiFetch(`/api/katu/admin/servicios/${id}/estado`, { metodo: 'PATCH', cuerpo: { activo }, token }),
  eliminarServicio: (token, id) =>
    apiFetch(`/api/katu/admin/servicios/${id}`, { metodo: 'DELETE', token }),

  packs: (token) => apiFetch('/api/katu/admin/packs', { token }),
  crearPack: (token, cuerpo) => apiFetch('/api/katu/admin/packs', { metodo: 'POST', cuerpo, token }),
  editarPack: (token, id, cuerpo) =>
    apiFetch(`/api/katu/admin/packs/${id}`, { metodo: 'PUT', cuerpo, token }),
  estadoPack: (token, id, activo) =>
    apiFetch(`/api/katu/admin/packs/${id}/estado`, { metodo: 'PATCH', cuerpo: { activo }, token }),
  eliminarPack: (token, id) => apiFetch(`/api/katu/admin/packs/${id}`, { metodo: 'DELETE', token }),

  categorias: (token) => apiFetch('/api/katu/admin/categorias', { token }),
  crearCategoria: (token, cuerpo) =>
    apiFetch('/api/katu/admin/categorias', { metodo: 'POST', cuerpo, token }),
  editarCategoria: (token, id, cuerpo) =>
    apiFetch(`/api/katu/admin/categorias/${id}`, { metodo: 'PUT', cuerpo, token }),
  eliminarCategoria: (token, id) =>
    apiFetch(`/api/katu/admin/categorias/${id}`, { metodo: 'DELETE', token }),

  precios: (token) => apiFetch('/api/katu/admin/precios', { token }),
  crearPrecio: (token, cuerpo) => apiFetch('/api/katu/admin/precios', { metodo: 'POST', cuerpo, token }),
  editarPrecio: (token, id, cuerpo) =>
    apiFetch(`/api/katu/admin/precios/${id}`, { metodo: 'PUT', cuerpo, token }),
  eliminarPrecio: (token, id) => apiFetch(`/api/katu/admin/precios/${id}`, { metodo: 'DELETE', token }),

  facultades: (token) => apiFetch('/api/hub/facultades', { token }),
  crearFacultad: (token, cuerpo) => apiFetch('/api/hub/admin/facultades', { metodo: 'POST', cuerpo, token }),
  editarFacultad: (token, id, cuerpo) =>
    apiFetch(`/api/hub/admin/facultades/${id}`, { metodo: 'PUT', cuerpo, token }),
  eliminarFacultad: (token, id) => apiFetch(`/api/hub/admin/facultades/${id}`, { metodo: 'DELETE', token }),

  subirImagen: async (token, archivo) => {
    const datos = new FormData()
    datos.append('archivo', archivo)
    const res = await fetch(`${BASE}/api/katu/admin/imagenes`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${token}` },
      body: datos,
    })
    const texto = await res.text()
    const data = texto ? JSON.parse(texto) : null
    if (!res.ok) {
      throw new Error(data?.error?.message || 'No se pudo subir la imagen')
    }
    return data
  },
}
