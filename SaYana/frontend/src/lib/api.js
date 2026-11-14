const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080'

export { BASE }

export async function apiFetch(ruta, { metodo = 'GET', cuerpo, token } = {}) {
  const esFormData = typeof FormData !== 'undefined' && cuerpo instanceof FormData
  const res = await fetch(`${BASE}${ruta}`, {
    method: metodo,
    headers: {
      ...(!esFormData && cuerpo ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: esFormData ? cuerpo : cuerpo ? JSON.stringify(cuerpo) : undefined,
  })

  const texto = await res.text()
  const data = texto ? JSON.parse(texto) : null

  if (!res.ok) {
    const err = new Error(data?.error?.message || `Error ${res.status}`)
    err.status = res.status
    err.code = data?.error?.code
    err.details = data?.error?.details || []
    throw err
  }

  return data
}
