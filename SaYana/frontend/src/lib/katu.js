import { apiFetch, BASE } from './api.js'

const qs = (params) => {
  const query = new URLSearchParams()
  Object.entries(params || {}).forEach(([clave, valor]) => {
    if (valor !== undefined && valor !== null && valor !== '') {
      query.set(clave, valor)
    }
  })
  const texto = query.toString()
  return texto ? `?${texto}` : ''
}

export const urlImagen = (ruta) => {
  if (!ruta) {
    return null
  }
  return ruta.startsWith('/api/') ? `${BASE}${ruta}` : ruta
}

const IMAGENES_CATEGORIA = {
  constancias: '/brand/katu/constancias.jpg',
  matricula: '/brand/katu/matricula.jpg',
  cartas: '/brand/katu/cartas.jpg',
  certificados: '/brand/katu/certificados.jpg',
  grados: '/brand/katu/grados.jpg',
  cursos: '/brand/katu/cursos.jpg',
  otros: '/brand/katu/otros.jpg',
}

export const imagenServicio = (servicio) =>
  servicio?.imagen || IMAGENES_CATEGORIA[servicio?.categoriaSlug] || '/brand/katu/certificados.jpg'

export const imagenPack = (pack) => pack?.imagen || '/brand/katu/pack.jpg'

export const katuApi = {
  categorias: (token) => apiFetch('/api/katu/categorias', { token }),
  paraTi: (token, params) => apiFetch(`/api/katu/para-ti${qs(params)}`, { token }),
  catalogo: (token, params) => apiFetch(`/api/katu/catalogo${qs(params)}`, { token }),
  servicio: (token, id, facultad) => apiFetch(`/api/katu/servicios/${id}${qs({ facultad })}`, { token }),
  packs: (token, facultad) => apiFetch(`/api/katu/packs${qs({ facultad })}`, { token }),
  pack: (token, id, facultad) => apiFetch(`/api/katu/packs/${id}${qs({ facultad })}`, { token }),
  carrito: (token) => apiFetch('/api/katu/carrito', { token }),
  agregar: (token, cuerpo) => apiFetch('/api/katu/carrito/items', { metodo: 'POST', cuerpo, token }),
  actualizar: (token, id, cantidad) =>
    apiFetch(`/api/katu/carrito/items/${id}`, { metodo: 'PATCH', cuerpo: { cantidad }, token }),
  quitar: (token, id) => apiFetch(`/api/katu/carrito/items/${id}`, { metodo: 'DELETE', token }),
  vaciar: (token) => apiFetch('/api/katu/carrito', { metodo: 'DELETE', token }),
  crearOrden: (token, cuerpo) => apiFetch('/api/katu/ordenes', { metodo: 'POST', cuerpo, token }),
  ordenes: (token) => apiFetch('/api/katu/ordenes', { token }),
  orden: (token, codigo) => apiFetch(`/api/katu/ordenes/${codigo}`, { token }),
  pagar: (token, codigo, metodo) =>
    apiFetch(`/api/katu/ordenes/${codigo}/pagar`, { metodo: 'POST', cuerpo: { metodo }, token }),
  comprobante: (token, id) => apiFetch(`/api/katu/comprobantes/${id}`, { token }),
  descargarComprobante: async (token, id) => {
    const res = await fetch(`${BASE}/api/katu/comprobantes/${id}/pdf`, {
      headers: { Authorization: `Bearer ${token}` },
    })
    if (!res.ok) {
      throw new Error('No se pudo descargar el comprobante')
    }
    return res.blob()
  },
}
