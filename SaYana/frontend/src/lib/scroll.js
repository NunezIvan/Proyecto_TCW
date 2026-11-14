import { useEffect } from 'react'

export function useBloquearScroll(activo) {
  useEffect(() => {
    if (!activo) {
      return
    }
    const raiz = document.documentElement
    raiz.dataset.scrollBloqueado = 'true'
    return () => {
      delete raiz.dataset.scrollBloqueado
    }
  }, [activo])
}
