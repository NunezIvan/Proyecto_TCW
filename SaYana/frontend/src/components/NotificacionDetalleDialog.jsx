import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { apiFetch } from '../lib/api.js'
import { useAuth } from '../lib/auth.jsx'
import { SUBSISTEMA_LABEL, fechaHora } from '../lib/notificacionesFormato.js'
import NotificacionIcono from './NotificacionIcono.jsx'

export default function NotificacionDetalleDialog({ notificacion, visible, onHide }) {
  const { session } = useAuth()
  const navigate = useNavigate()
  const [detalle, setDetalle] = useState(null)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(false)

  useEffect(() => {
    if (!visible || !notificacion?.id) {
      return
    }
    let activo = true
    setCargando(true)
    setError(null)
    setDetalle(null)
    apiFetch(`/api/hub/notifications/${notificacion.id}`, { token: session.token })
      .then((data) => {
        if (activo) {
          setDetalle(data)
        }
      })
      .catch((err) => {
        if (activo) {
          setError(err.message)
        }
      })
      .finally(() => {
        if (activo) {
          setCargando(false)
        }
      })
    return () => {
      activo = false
    }
  }, [visible, notificacion?.id, session.token])

  const base = detalle || notificacion
  const accion =
    detalle?.referenciaTipo === 'COMPROBANTE'
      ? { label: 'Ir al comprobante', icon: 'pi pi-file-pdf', ruta: `/katu/comprobante/${detalle.referenciaId}` }
      : detalle?.referenciaTipo === 'SOLICITUD'
        ? { label: 'Ir a la solicitud', icon: 'pi pi-file-edit', ruta: `/kipu/solicitud/${detalle.referenciaId}` }
        : null

  const ir = () => {
    if (!accion) {
      return
    }
    onHide?.()
    navigate(accion.ruta)
  }

  return (
    <Dialog
      blockScroll
      header={
        <span className="notif-detalle-head">
          <NotificacionIcono subsistema={base?.subsistema} grande />
          <span>Detalle de la notificación</span>
        </span>
      }
      visible={visible}
      style={{ width: '540px' }}
      contentStyle={{ maxHeight: '65vh', overflowY: 'auto' }}
      onHide={onHide}
      data-testid="notif-detalle"
      footer={
        <div className="flex justify-content-end gap-2">
          <Button label="Cerrar" text onClick={onHide} />
          {accion && <Button label={accion.label} icon={accion.icon} onClick={ir} data-testid="notif-detalle-ir" />}
        </div>
      }
    >
      {cargando && (
        <div className="flex justify-content-center py-4">
          <ProgressSpinner style={{ width: '36px', height: '36px' }} />
        </div>
      )}
      {error && <Message severity="error" text={error} className="w-full" />}
      {base && !cargando && (
        <div className="notif-detalle">
          <p className="notif-detalle-mensaje">{base.mensaje}</p>
          <dl className="notif-detalle-filas">
            <div>
              <dt>Tipo</dt>
              <dd>{base.tipo}</dd>
            </div>
            <div>
              <dt>Origen</dt>
              <dd>{base.subsistema ? SUBSISTEMA_LABEL[base.subsistema] || base.subsistema : 'SaYana (general)'}</dd>
            </div>
            <div>
              <dt>Fecha</dt>
              <dd>{fechaHora(base.creadoEn)}</dd>
            </div>
            <div>
              <dt>Estado</dt>
              <dd>{base.leida ? 'Leída' : 'No leída'}</dd>
            </div>
            {(detalle?.detalle || []).map((fila) => (
              <div key={fila.etiqueta}>
                <dt>{fila.etiqueta}</dt>
                <dd>{fila.valor}</dd>
              </div>
            ))}
          </dl>
        </div>
      )}
    </Dialog>
  )
}
