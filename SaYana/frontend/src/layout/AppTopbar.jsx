import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import VistaSelector from '../components/VistaSelector.jsx'
import UserMenu from '../components/UserMenu.jsx'
import NotificationsPopover from '../components/NotificationsPopover.jsx'
import NotificacionDetalleDialog from '../components/NotificacionDetalleDialog.jsx'
import { useTema } from '../lib/tema.jsx'
import { useNotificaciones } from '../lib/notificaciones.jsx'

export default function AppTopbar({ onTogglePanel }) {
  const { tema, alternarTema } = useTema()
  const { noLeidas } = useNotificaciones()
  const [notifAbierto, setNotifAbierto] = useState(false)
  const [detalleNotif, setDetalleNotif] = useState(null)
  const notifRef = useRef(null)

  useEffect(() => {
    if (!notifAbierto) {
      return
    }
    const cerrarFuera = (evento) => {
      if (notifRef.current && !notifRef.current.contains(evento.target)) {
        setNotifAbierto(false)
      }
    }
    const cerrarEscape = (evento) => {
      if (evento.key === 'Escape') {
        setNotifAbierto(false)
      }
    }
    document.addEventListener('mousedown', cerrarFuera)
    document.addEventListener('keydown', cerrarEscape)
    return () => {
      document.removeEventListener('mousedown', cerrarFuera)
      document.removeEventListener('keydown', cerrarEscape)
    }
  }, [notifAbierto])

  return (
    <header className="layout-topbar">
      <button
        type="button"
        className="topbar-icono"
        onClick={onTogglePanel}
        aria-label="Mostrar u ocultar el panel de navegación"
      >
        <i className="pi pi-bars" aria-hidden="true" />
      </button>

      <Link to="/hub" className="topbar-marca">
        <img src="/brand/sayana-mark.svg" alt="SaYana" />
        <span>SaYana</span>
      </Link>

      <Breadcrumbs />
      <VistaSelector />

      <div className="layout-topbar-right">
        <div className="notif-wrap" ref={notifRef}>
          <button
            type="button"
            className="topbar-icono topbar-campana"
            onClick={() => setNotifAbierto((v) => !v)}
            aria-label="Notificaciones"
            aria-expanded={notifAbierto}
            data-testid="abrir-notificaciones"
          >
            <i className="pi pi-bell" aria-hidden="true" />
            {noLeidas > 0 && (
              <span className="topbar-badge" data-testid="badge-notificaciones">
                {noLeidas}
              </span>
            )}
          </button>
          {notifAbierto && (
            <NotificationsPopover onDetalle={setDetalleNotif} onCerrar={() => setNotifAbierto(false)} />
          )}
        </div>
        <button
          type="button"
          className="topbar-icono"
          onClick={alternarTema}
          aria-label={tema === 'oscuro' ? 'Activar tema claro' : 'Activar tema oscuro'}
          data-testid="toggle-tema"
        >
          <i className={`pi ${tema === 'oscuro' ? 'pi-sun' : 'pi-moon'}`} aria-hidden="true" />
        </button>
        <UserMenu />
      </div>
      <NotificacionDetalleDialog
        notificacion={detalleNotif}
        visible={Boolean(detalleNotif)}
        onHide={() => setDetalleNotif(null)}
      />
    </header>
  )
}
