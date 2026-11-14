import { useCallback, useState } from 'react'

export function useLocalStorage(clave, inicial) {
  const [valor, setValor] = useState(() => {
    try {
      const raw = localStorage.getItem(clave)
      return raw !== null ? JSON.parse(raw) : inicial
    } catch {
      return inicial
    }
  })

  const set = useCallback(
    (nuevo) => {
      setValor((prev) => {
        const siguiente = typeof nuevo === 'function' ? nuevo(prev) : nuevo
        try {
          localStorage.setItem(clave, JSON.stringify(siguiente))
        } catch {
          /* sin almacenamiento */
        }
        return siguiente
      })
    },
    [clave],
  )

  return [valor, set]
}
