import { APPS } from '../lib/modules.js'

const SUBSISTEMAS = Object.fromEntries(APPS.map((app) => [app.key.toUpperCase(), app]))

export default function NotificacionIcono({ subsistema, grande = false }) {
  const app = subsistema ? SUBSISTEMAS[subsistema] : null
  const clases = `notif-icono ${grande ? 'notif-icono-lg' : ''}`
  if (!app || app.key === 'hub') {
    return (
      <span className={`${clases} notif-icono-sayana`} title="Notificación de SaYana" aria-label="SaYana">
        <img src="/brand/sayana-mark.svg" alt="" aria-hidden="true" />
      </span>
    )
  }
  return (
    <span
      className={clases}
      style={{ '--notif-color': app.color }}
      title={app.nombre}
      aria-label={app.nombre}
    >
      <img src={app.logo} alt="" aria-hidden="true" />
    </span>
  )
}
