import { useEffect } from 'react'
import { Link } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import NotificacionIcono from './NotificacionIcono.jsx'
import { useNotificaciones } from '../lib/notificaciones.jsx'
import { fechaHora } from '../lib/notificacionesFormato.js'

export default function NotificationsPopover({ onDetalle, onCerrar }) {
  const { items, noLeidas, cargando, error, cargar, marcarLeida, eliminar, limpiar } = useNotificaciones()

  useEffect(() => {
    cargar()
  }, [cargar])

  return (
    <div className="notif-popup" role="dialog" aria-label="Notificaciones" data-testid="notif-popup">
      <div className="notif-popup-cabecera">
        <span className="notif-popup-titulo">Notificaciones</span>
        <span className="notif-popup-utilidades">
          {items.length > 0 && (
            <Button
              label="Limpiar"
              icon="pi pi-trash"
              text
              size="small"
              severity="danger"
              aria-label="Borrar todas las notificaciones"
              onClick={limpiar}
              data-testid="notif-limpiar"
            />
          )}
          <span className="notif-contador" data-testid="contador-notif">
            {noLeidas}
          </span>
        </span>
      </div>

      {cargando && (
        <div className="notif-popup-estado">
          <ProgressSpinner style={{ width: '30px', height: '30px' }} />
        </div>
      )}
      {error && <Message severity="error" text={error} className="w-full" />}
      {!cargando && items.length === 0 && (
        <p className="notif-popup-vacio">No tienes notificaciones por ahora.</p>
      )}

      <ul className="notif-lista">
        {items.map((n) => (
          <li key={n.id} className={`notif-item ${n.leida ? 'leida' : 'no-leida'}`}>
            <NotificacionIcono subsistema={n.subsistema} />
            <div className="notif-mensaje">
              <div className="notif-hist-linea">
                <span className="notif-tipo">{n.tipo}</span>
                {!n.leida && <span className="notif-punto" aria-label="No leída" />}
              </div>
              <p className="m-0">{n.mensaje}</p>
              <span className="notif-fecha">{fechaHora(n.creadoEn)}</span>
              <div className="notif-acciones">
                <Button
                  icon="pi pi-info-circle"
                  size="small"
                  text
                  rounded
                  aria-label="Ver detalle"
                  onClick={() => onDetalle?.(n)}
                  data-testid={`notif-ver-${n.id}`}
                />
                {!n.leida && (
                  <Button
                    label="Marcar leída"
                    size="small"
                    text
                    className="notif-marcar"
                    onClick={() => marcarLeida(n.id)}
                  />
                )}
                <Button
                  icon="pi pi-trash"
                  size="small"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar notificación"
                  onClick={() => eliminar(n.id)}
                  data-testid={`notif-eliminar-${n.id}`}
                />
              </div>
            </div>
          </li>
        ))}
      </ul>

      <div className="notif-popup-pie">
        <Link to="/notificaciones" className="notif-ver-historial" onClick={() => onCerrar?.()}>
          Ver historial de notificaciones
        </Link>
      </div>
    </div>
  )
}
