import { useEffect, useState } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import { motion } from 'framer-motion'
import { useLocalStorage } from '../lib/prefs.js'
import { useAnimaciones } from '../lib/animaciones.js'
import { useModuleTransition } from '../lib/transition.jsx'
import { VistaProvider } from '../lib/vista.jsx'
import { KatuFiltroProvider } from '../lib/katuFiltro.jsx'
import AppTopbar from './AppTopbar.jsx'
import AppSidebar from './AppSidebar.jsx'
import AppFooter from './AppFooter.jsx'
import ModuleHeader from '../components/ModuleHeader.jsx'
import RouteProgress from '../components/RouteProgress.jsx'
import TransicionBarras from '../components/TransicionBarras.jsx'

export default function AppLayout() {
  const [colapsado, setColapsado] = useLocalStorage('sayana.panel.colapsado', false)
  const [drawer, setDrawer] = useState(false)
  const location = useLocation()
  const { animaciones } = useAnimaciones()
  const { overlay, alCompletar } = useModuleTransition()

  useEffect(() => {
    setDrawer(false)
  }, [location.pathname])

  const alternarPanel = () => {
    if (window.innerWidth < 768) {
      setDrawer((v) => !v)
    } else {
      setColapsado((v) => !v)
    }
  }

  return (
    <VistaProvider>
      <KatuFiltroProvider>
        <div className={`layout-wrapper ${colapsado ? 'panel-colapsado' : ''}`}>
          <a href="#contenido-principal" className="salto-contenido">
            Saltar al contenido
          </a>
          <RouteProgress />
          <AppTopbar onTogglePanel={alternarPanel} />
          <AppSidebar colapsado={colapsado} drawerAbierto={drawer} onNavegar={() => setDrawer(false)} />
          {drawer && <div className="layout-backdrop" onClick={() => setDrawer(false)} role="presentation" />}
          <ModuleHeader />
          <div className="layout-main-container">
            <main className="layout-main" id="contenido-principal">
              <motion.div
                key={location.pathname}
                initial={animaciones ? { opacity: 0, y: 10 } : false}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.25, ease: 'easeOut' }}
              >
                <Outlet />
              </motion.div>
            </main>
            <AppFooter />
          </div>
          <TransicionBarras overlay={overlay} onCompletar={alCompletar} />
        </div>
      </KatuFiltroProvider>
    </VistaProvider>
  )
}
