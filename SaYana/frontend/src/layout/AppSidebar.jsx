import { Fragment, useMemo, useState } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import { APPS } from '../lib/modules.js'
import { usePermisos } from '../lib/permisos.js'
import { useModuleTransition } from '../lib/transition.jsx'
import FrameBorder from '../components/FrameBorder.jsx'

const HUB = { nombre: 'SaYana', color: '#7A1C24', logo: '/brand/sayana-logo.png' }

function construirMenu(permisos) {
  const aplicaciones = APPS.filter((app) => app.key !== 'hub')

  const secciones = [
    {
      header: null,
      items: [{ label: 'Inicio', icono: 'pi-home', to: '/hub' }],
    },
  ]

  secciones.push({
    header: 'Aplicaciones',
    items: aplicaciones.map((app) => ({
      label: app.nombre.replace('SaYana ', ''),
      to: app.ruta,
      app,
    })),
  })

  const admin = []
  if (permisos.puedeGestionarUsuarios) {
    admin.push({ label: 'Usuarios', icono: 'pi-users', to: '/admin/usuarios' })
  }
  if (permisos.global) {
    admin.push({ label: 'Tipos de documento', icono: 'pi-id-card', to: '/admin/tipos-documento' })
    admin.push({ label: 'Roles', icono: 'pi-shield', to: '/admin/roles' })
    admin.push({ label: 'Facultades', icono: 'pi-building', to: '/admin/facultades' })
  }
  if (permisos.puedeDashboard) {
    admin.push({ label: 'Dashboard', icono: 'pi-chart-bar', to: '/admin/dashboard' })
  }
  if (permisos.puedeMantener) {
    admin.push({ label: 'Mantenimiento', icono: 'pi-wrench', to: '/admin/mantenimiento' })
  }
  if (admin.length > 0) {
    secciones.push({ header: 'Administración', items: admin })
  }

  secciones.push({
    header: 'Cuenta',
    items: [
      { label: 'Mi cuenta', icono: 'pi-user', to: '/perfil' },
      { label: 'Mis comprobantes', icono: 'pi-wallet', to: '/wallet' },
      { label: 'Historial de notificaciones', icono: 'pi-bell', to: '/notificaciones' },
    ],
  })

  return secciones
}

export default function AppSidebar({ colapsado, drawerAbierto, onNavegar }) {
  const { transicionar } = useModuleTransition()
  const { pathname, search } = useLocation()
  const permisos = usePermisos()
  const secciones = useMemo(() => construirMenu(permisos), [permisos])
  const [hover, setHover] = useState(null)

  const esActivo = (item) => {
    if (item.tab) {
      return pathname === '/perfil' && (new URLSearchParams(search).get('tab') || 'datos') === item.tab
    }
    if (item.to === '/hub') {
      return pathname === '/hub'
    }
    return pathname === item.to || pathname.startsWith(`${item.to}/`)
  }

  const mostrar = (item) => (evento) => {
    if (!item.app) {
      return
    }
    const rect = evento.currentTarget.getBoundingClientRect()
    setHover({ app: item.app, top: rect.top, left: rect.right + 10 })
  }
  const ocultar = () => setHover(null)

  const navegar = (item) => (evento) => {
    evento.preventDefault()
    onNavegar?.()
    if (item.app) {
      transicionar({
        key: item.app.key,
        ruta: item.app.ruta,
        nombre: item.app.nombre,
        color: item.app.color,
        logo: item.app.logoCompleto || item.app.logo,
      })
    } else {
      transicionar({ key: 'hub', ruta: item.to, nombre: HUB.nombre, color: HUB.color, logo: HUB.logo })
    }
  }

  return (
    <aside
      className={`layout-sidebar ${colapsado ? 'colapsado' : ''} ${drawerAbierto ? 'drawer-abierto' : ''}`}
      aria-label="Navegación principal"
    >
      <ul className="layout-menu">
        {secciones.map((seccion) => (
          <Fragment key={seccion.header || 'inicio'}>
            {seccion.header && <li className="layout-menu-header">{seccion.header}</li>}
            {seccion.items.map((item) => (
              <li className="layout-menu-item" key={item.to}>
                <NavLink
                  to={item.to}
                  end={item.to === '/hub'}
                  title={colapsado ? item.label : undefined}
                  className={() => (esActivo(item) ? 'active' : undefined)}
                  onClick={navegar(item)}
                  onMouseEnter={mostrar(item)}
                  onMouseLeave={ocultar}
                  onFocus={mostrar(item)}
                  onBlur={ocultar}
                  style={item.app ? { '--item-color': item.app.color } : undefined}
                >
                  {item.app ? (
                    <img className="menu-simbolo" src={item.app.logo} alt="" aria-hidden="true" />
                  ) : (
                    <i className={`pi ${item.icono}`} aria-hidden="true" />
                  )}
                  <span className="menu-etiqueta">{item.label}</span>
                </NavLink>
              </li>
            ))}
          </Fragment>
        ))}
      </ul>

      {hover && (
        <div
          className="app-hover-card"
          style={{ top: hover.top, left: hover.left, '--eco-color': hover.app.color }}
          role="tooltip"
        >
          <FrameBorder overlay color={hover.app.color} grosor={8} />
          <img src={hover.app.logoCompleto} alt={`Logo ${hover.app.nombre}`} />
          <strong>{hover.app.nombre}</strong>
          <p>{hover.app.descripcion}</p>
        </div>
      )}
    </aside>
  )
}
