import { Link, useLocation } from 'react-router-dom'
import { appPorRuta } from '../lib/modules.js'

const ETIQUETAS = {
  '/wallet': 'Mis comprobantes',
  '/notificaciones': 'Historial de notificaciones',
  '/perfil': 'Mi cuenta',
  '/admin/usuarios': 'Usuarios',
  '/admin/tipos-documento': 'Tipos de documento',
  '/admin/roles': 'Roles',
  '/admin/facultades': 'Facultades',
  '/admin/dashboard': 'Dashboard',
  '/admin/mantenimiento': 'Mantenimiento',
}

const KIPU = {
  '/kipu': 'Trámites en línea',
  '/kipu/mis-tramites': 'Mis trámites',
  '/kipu/bandeja': 'Bandeja',
}

const KANCHA = {
  '/kancha': 'Inicio',
  '/kancha/espacios': 'Espacios',
  '/kancha/reservas': 'Mis reservas',
  '/kancha/incidencias': 'Incidencias',
  '/kancha/bandeja': 'Bandeja',
}

const KATU = {
  '/katu/tramites': 'Trámites',
  '/katu/packs': 'Packs',
  '/katu/carrito': 'Carrito',
  '/katu/mis-compras': 'Mis compras',
}

function etiquetaActual(pathname) {
  if (pathname === '/hub') {
    return 'Inicio'
  }
  if (pathname === '/katu') {
    return 'Para ti'
  }
  if (KATU[pathname]) {
    return KATU[pathname]
  }
  if (pathname.startsWith('/katu/servicio/')) {
    return 'Detalle del servicio'
  }
  if (pathname.startsWith('/katu/pack/') || pathname.startsWith('/katu/packs/')) {
    return 'Detalle del pack'
  }
  if (pathname.startsWith('/katu/ticket/')) {
    return 'Ticket de pago'
  }
  if (pathname.startsWith('/katu/comprobante/')) {
    return 'Comprobante'
  }
  if (KIPU[pathname]) {
    return KIPU[pathname]
  }
  if (pathname.startsWith('/kipu/tramites/')) {
    return 'Detalle del trámite'
  }
  if (pathname.startsWith('/kipu/solicitud/')) {
    return 'Solicitud'
  }
  if (KANCHA[pathname]) {
    return KANCHA[pathname]
  }
  if (pathname.startsWith('/kancha/reservas/')) {
    return 'Detalle de reserva'
  }
  if (pathname.startsWith('/kancha/incidencias/')) {
    return 'Detalle de incidencia'
  }
  return ETIQUETAS[pathname] || 'Inicio'
}

export default function Breadcrumbs() {
  const { pathname } = useLocation()
  const app = appPorRuta(pathname)
  const esCuenta = pathname === '/wallet' || pathname === '/perfil' || pathname === '/notificaciones'
  const esAdmin = pathname.startsWith('/admin')
  const esSubsistema = ['katu', 'kipu', 'kancha'].includes(app.key) && pathname.startsWith(app.ruta)
  const seccion = esCuenta ? 'Cuenta' : esAdmin ? 'Administración' : esSubsistema ? app.nombre.replace('SaYana ', '') : null
  const actual = etiquetaActual(pathname)

  return (
    <nav className="breadcrumbs" aria-label="Ubicación">
      <Link to="/hub" className="breadcrumbs-app">
        <span className="breadcrumbs-dot breadcrumbs-dot-sayana" aria-hidden="true" />
        SaYana
      </Link>
      {seccion && (
        <>
          <i className="pi pi-angle-right" aria-hidden="true" />
          {esSubsistema ? (
            <Link to={app.ruta} className="breadcrumbs-seccion">
              <span className="breadcrumbs-dot" style={{ background: app.color }} aria-hidden="true" />
              {seccion}
            </Link>
          ) : (
            <span className="breadcrumbs-seccion-simple">{seccion}</span>
          )}
        </>
      )}
      {actual && (
        <>
          <i className="pi pi-angle-right" aria-hidden="true" />
          <span aria-current="page">{actual}</span>
        </>
      )}
    </nav>
  )
}
