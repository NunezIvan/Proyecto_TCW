import { createContext, useCallback, useContext, useMemo, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { appPorRuta } from './modules.js'
import { useAnimaciones } from './animaciones.js'

const TransitionContext = createContext(null)

export function ModuleTransitionProvider({ children }) {
  const navigate = useNavigate()
  const location = useLocation()
  const { animaciones } = useAnimaciones()
  const [overlay, setOverlay] = useState(null)

  const transicionar = useCallback(
    (destino) => {
      if (!destino?.ruta) {
        return
      }
      const actual = appPorRuta(location.pathname)
      const mismoSubsistema = destino.key ? destino.key === actual.key : false
      if (!animaciones || mismoSubsistema) {
        navigate(destino.ruta)
        return
      }
      setOverlay({ destino, fase: 'entrada' })
    },
    [navigate, location.pathname, animaciones],
  )

  const cambiarApp = useCallback(
    (app) =>
      transicionar({
        key: app.key,
        ruta: app.ruta,
        nombre: app.nombre,
        color: app.color,
        logo: app.logoCompleto || app.logo,
      }),
    [transicionar],
  )

  const alCompletar = () => {
    if (!overlay) {
      return
    }
    if (overlay.fase === 'entrada') {
      navigate(overlay.destino.ruta)
      setOverlay({ ...overlay, fase: 'salida' })
    } else {
      setOverlay(null)
    }
  }

  const value = useMemo(
    () => ({ cambiarApp, transicionar, overlay, alCompletar }),
    [cambiarApp, transicionar, overlay],
  )

  return <TransitionContext.Provider value={value}>{children}</TransitionContext.Provider>
}

export function useModuleTransition() {
  return useContext(TransitionContext)
}
