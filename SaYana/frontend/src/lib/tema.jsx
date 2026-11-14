import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'

const TemaContext = createContext(null)

const CLAVE = 'sayana.tema'
const TEMAS = {
  claro: '/themes/lara-light-cyan.css',
  oscuro: '/themes/lara-dark-cyan.css',
}

function temaInicial() {
  try {
    const guardado = localStorage.getItem(CLAVE)
    if (guardado === 'claro' || guardado === 'oscuro') {
      return guardado
    }
  } catch {
    /* sin almacenamiento */
  }
  return window.matchMedia?.('(prefers-color-scheme: dark)').matches ? 'oscuro' : 'claro'
}

function aplicar(tema) {
  document.documentElement.dataset.tema = tema
  const enlace = document.getElementById('tema-prime')
  if (enlace) {
    enlace.href = TEMAS[tema]
  }
}

export function TemaProvider({ children }) {
  const [tema, setTemaEstado] = useState(temaInicial)

  useEffect(() => {
    aplicar(tema)
    try {
      localStorage.setItem(CLAVE, tema)
    } catch {
      /* sin almacenamiento */
    }
  }, [tema])

  const setTema = useCallback((valor) => {
    if (valor === 'claro' || valor === 'oscuro') {
      setTemaEstado(valor)
    }
  }, [])

  const alternarTema = useCallback(() => {
    setTemaEstado((prev) => (prev === 'oscuro' ? 'claro' : 'oscuro'))
  }, [])

  const value = useMemo(() => ({ tema, setTema, alternarTema }), [tema, setTema, alternarTema])

  return <TemaContext.Provider value={value}>{children}</TemaContext.Provider>
}

export function useTema() {
  return useContext(TemaContext)
}
