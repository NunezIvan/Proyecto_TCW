import { apiFetch } from './api.js'

export const TERMINAL_RESEÑABLE = {
  SOLICITUD: ['APROBADO', 'RECHAZADO'],
  RESERVA: ['APROBADA'],
  INCIDENCIA: ['RESUELTO', 'CERRADO'],
}

export const puedeReseñar = (tipo, estado) =>
  (TERMINAL_RESEÑABLE[tipo] || []).includes(estado)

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

export const resenasApi = {
  resumen: (token, { modulo, tipo, referenciaId }) =>
    apiFetch(
      `/api/resenas?modulo=${modulo}&tipo=${tipo}&referenciaId=${referenciaId}`,
      { token },
    ),
  guardar: (token, cuerpo) =>
    apiFetch('/api/resenas', { metodo: 'POST', cuerpo, token }),
  bandeja: (token, params) => apiFetch(`/api/resenas/bandeja${qs(params)}`, { token }),
}
