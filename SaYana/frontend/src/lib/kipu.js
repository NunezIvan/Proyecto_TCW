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

export const ESTADOS_KIPU = {
  REGISTRADO: { label: 'Registrado', severity: 'info' },
  OBSERVADO: { label: 'Observado', severity: 'warning' },
  CORREGIDO: { label: 'Corregido', severity: 'info' },
  APROBADO: { label: 'Aprobado', severity: 'success' },
  RECHAZADO: { label: 'Rechazado', severity: 'danger' },
}

export const fechaDia = (iso) => {
  if (!iso) {
    return '—'
  }
  return new Date(`${iso}T00:00:00`).toLocaleDateString('es-PE', { dateStyle: 'medium' })
}

export const descargarBlob = (blob, nombre) => {
  const url = URL.createObjectURL(blob)
  const enlace = document.createElement('a')
  enlace.href = url
  enlace.download = nombre || 'archivo'
  document.body.appendChild(enlace)
  enlace.click()
  enlace.remove()
  URL.revokeObjectURL(url)
}

export const kipuApi = {
  categorias: (token, facultad) => apiFetch(`/api/kipu/categorias${qs({ facultad })}`, { token }),
  tramites: (token, params) => apiFetch(`/api/kipu/tramites${qs(params)}`, { token }),
  tramite: (token, id, facultad) => apiFetch(`/api/kipu/tramites/${id}${qs({ facultad })}`, { token }),
  perfil: (token) => apiFetch('/api/hub/profile', { token }),

  crearSolicitud: (token, cuerpo) =>
    apiFetch('/api/kipu/solicitudes', { metodo: 'POST', cuerpo, token }),
  solicitudes: (token) => apiFetch('/api/kipu/solicitudes', { token }),
  solicitud: (token, id) => apiFetch(`/api/kipu/solicitudes/${id}`, { token }),
  subirDocumentoResultado: (token, id, archivo, nombre, descripcion) => {
    const datos = new FormData()
    datos.append('archivo', archivo)
    if (nombre) datos.append('nombre', nombre)
    if (descripcion) datos.append('descripcion', descripcion)
    return apiFetch(`/api/kipu/solicitudes/${id}/documentos-resultado`, {
      metodo: 'POST',
      cuerpo: datos,
      token,
    })
  },
  eliminarDocumentoResultado: (token, id, documentoId) =>
    apiFetch(`/api/kipu/solicitudes/${id}/documentos-resultado/${documentoId}`, {
      metodo: 'DELETE',
      token,
    }),
  subirRequisito: (token, id, requisitoId, archivo) => {
    const datos = new FormData()
    datos.append('archivo', archivo)
    return apiFetch(`/api/kipu/solicitudes/${id}/requisitos/${requisitoId}/archivo`, {
      metodo: 'POST',
      cuerpo: datos,
      token,
    })
  },
  crearPago: (token, id) => apiFetch(`/api/kipu/solicitudes/${id}/pago`, { metodo: 'POST', token }),
  corregir: (token, id, cuerpo) =>
    apiFetch(`/api/kipu/solicitudes/${id}/corregir`, { metodo: 'POST', cuerpo, token }),
  revisar: (token, id, cuerpo) =>
    apiFetch(`/api/kipu/solicitudes/${id}/estado`, { metodo: 'PATCH', cuerpo, token }),
  revisarRequisito: (token, id, requisitoId, cuerpo) =>
    apiFetch(`/api/kipu/solicitudes/${id}/requisitos/${requisitoId}/revision`, {
      metodo: 'PATCH',
      cuerpo,
      token,
    }),
  bandeja: (token, facultad, unidad) => apiFetch(`/api/kipu/bandeja${qs({ facultad, unidad })}`, { token }),
  dependencias: (token, facultad) => apiFetch(`/api/kipu/dependencias${qs({ facultad })}`, { token }),
  tomar: (token, id) => apiFetch(`/api/kipu/solicitudes/${id}/tomar`, { metodo: 'POST', token }),
  asignar: (token, id, usuarioId) =>
    apiFetch(`/api/kipu/solicitudes/${id}/asignar`, { metodo: 'PATCH', cuerpo: { usuarioId }, token }),
  derivar: (token, id, destinoId, nota) =>
    apiFetch(`/api/kipu/solicitudes/${id}/derivar`, { metodo: 'POST', cuerpo: { destinoId, nota }, token }),
  devolver: (token, id, nota) =>
    apiFetch(`/api/kipu/solicitudes/${id}/devolver`, { metodo: 'POST', cuerpo: { nota }, token }),
  movimientos: (token, id) => apiFetch(`/api/kipu/solicitudes/${id}/movimientos`, { token }),
  agregarNota: (token, id, texto) =>
    apiFetch(`/api/kipu/solicitudes/${id}/notas`, { metodo: 'POST', cuerpo: { texto }, token }),
  descargar: async (token, ruta) => {
    const res = await fetch(`${BASE}${ruta}`, { headers: { Authorization: `Bearer ${token}` } })
    if (!res.ok) {
      throw new Error('No se pudo descargar el archivo')
    }
    return res.blob()
  },

  adminPagos: (token) => apiFetch('/api/kipu/admin/pagos', { token }),
  adminDependencias: (token) => apiFetch('/api/kipu/admin/dependencias', { token }),
  adminCrearDependencia: (token, cuerpo) =>
    apiFetch('/api/kipu/admin/dependencias', { metodo: 'POST', cuerpo, token }),
  adminEditarDependencia: (token, id, cuerpo) =>
    apiFetch(`/api/kipu/admin/dependencias/${id}`, { metodo: 'PUT', cuerpo, token }),
  adminPersonal: (token, id) => apiFetch(`/api/kipu/admin/dependencias/${id}/personal`, { token }),
  adminGuardarPersonal: (token, id, usuarios) =>
    apiFetch(`/api/kipu/admin/dependencias/${id}/personal`, { metodo: 'PUT', cuerpo: { usuarios }, token }),
  adminRuta: (token, tramiteId) => apiFetch(`/api/kipu/admin/tramites/${tramiteId}/ruta`, { token }),
  adminGuardarRuta: (token, tramiteId, pasos) =>
    apiFetch(`/api/kipu/admin/tramites/${tramiteId}/ruta`, { metodo: 'PUT', cuerpo: { pasos }, token }),
  adminReembolsar: (token, solicitudId, cuerpo) =>
    apiFetch(`/api/kipu/admin/pagos/${solicitudId}/reembolso`, { metodo: 'PATCH', cuerpo, token }),
  adminTramites: (token) => apiFetch('/api/kipu/admin/tramites', { token }),
  adminCrear: (token, cuerpo) =>
    apiFetch('/api/kipu/admin/tramites', { metodo: 'POST', cuerpo, token }),
  adminEditar: (token, id, cuerpo) =>
    apiFetch(`/api/kipu/admin/tramites/${id}`, { metodo: 'PUT', cuerpo, token }),
  adminDisponible: (token, id, disponible) =>
    apiFetch(`/api/kipu/admin/tramites/${id}/disponible`, {
      metodo: 'PATCH',
      cuerpo: { disponible },
      token,
    }),
  adminEliminar: (token, id) =>
    apiFetch(`/api/kipu/admin/tramites/${id}`, { metodo: 'DELETE', token }),
  adminRequisitos: (token, id) => apiFetch(`/api/kipu/admin/tramites/${id}/requisitos`, { token }),
  adminCrearRequisito: (token, id, cuerpo) =>
    apiFetch(`/api/kipu/admin/tramites/${id}/requisitos`, { metodo: 'POST', cuerpo, token }),
  adminEditarRequisito: (token, id, requisitoId, cuerpo) =>
    apiFetch(`/api/kipu/admin/tramites/${id}/requisitos/${requisitoId}`, {
      metodo: 'PUT',
      cuerpo,
      token,
    }),
  adminEliminarRequisito: (token, id, requisitoId) =>
    apiFetch(`/api/kipu/admin/tramites/${id}/requisitos/${requisitoId}`, {
      metodo: 'DELETE',
      token,
    }),
  adminPlantillas: (token, id) => apiFetch(`/api/kipu/admin/tramites/${id}/plantillas`, { token }),
  adminSubirPlantilla: (token, id, archivo, nombre, descripcion) => {
    const datos = new FormData()
    datos.append('archivo', archivo)
    if (nombre) {
      datos.append('nombre', nombre)
    }
    if (descripcion) {
      datos.append('descripcion', descripcion)
    }
    return apiFetch(`/api/kipu/admin/tramites/${id}/plantillas`, {
      metodo: 'POST',
      cuerpo: datos,
      token,
    })
  },
  adminEliminarPlantilla: (token, id, plantillaId) =>
    apiFetch(`/api/kipu/admin/tramites/${id}/plantillas/${plantillaId}`, {
      metodo: 'DELETE',
      token,
    }),
}
