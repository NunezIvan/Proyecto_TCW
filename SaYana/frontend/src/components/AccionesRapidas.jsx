import { Link } from 'react-router-dom'
import { APPS } from '../lib/modules.js'
import { usePermisos } from '../lib/permisos.js'
import FrameBorder from './FrameBorder.jsx'

const COMPROBANTES = { label: 'Ver mis comprobantes', to: '/wallet', icono: 'pi-wallet' }
const PERFIL = { label: 'Editar mi perfil', to: '/perfil', icono: 'pi-user' }

const ACCIONES = {
  hub: {
    SOLICITANTE: [COMPROBANTES, PERFIL],
    TECNICO: [COMPROBANTES, PERFIL],
    SUPERVISOR: [{ label: 'Ver indicadores', to: '/admin/dashboard', icono: 'pi-chart-bar' }, COMPROBANTES],
    ADMINISTRADOR: [
      { label: 'Usuarios y roles', to: '/admin/usuarios', icono: 'pi-users' },
      { label: 'Facultades', to: '/admin/facultades', icono: 'pi-building' },
      { label: 'Ver indicadores', to: '/admin/dashboard', icono: 'pi-chart-bar' },
    ],
  },
  katu: {
    SOLICITANTE: [
      { label: 'Pagar una tasa', to: '/katu', icono: 'pi-shopping-cart' },
      { label: 'Consultar el tarifario', to: '/katu', icono: 'pi-list' },
    ],
    TECNICO: [{ label: 'Consultar el tarifario', to: '/katu', icono: 'pi-list' }],
    SUPERVISOR: [
      { label: 'Consultar el tarifario', to: '/katu', icono: 'pi-list' },
      { label: 'Mantenimiento', to: '/admin/mantenimiento', icono: 'pi-wrench' },
    ],
    ADMINISTRADOR: [
      { label: 'Mantenimiento', to: '/admin/mantenimiento', icono: 'pi-wrench' },
      { label: 'Consultar el tarifario', to: '/katu', icono: 'pi-list' },
    ],
  },
  kipu: {
    SOLICITANTE: [
      { label: 'Iniciar un trámite', to: '/kipu', icono: 'pi-send' },
      { label: 'Seguir un expediente', to: '/kipu/mis-tramites', icono: 'pi-clock' },
    ],
    TECNICO: [{ label: 'Atender expedientes', to: '/kipu/bandeja', icono: 'pi-check-square' }],
    SUPERVISOR: [{ label: 'Supervisar expedientes', to: '/kipu/bandeja', icono: 'pi-chart-bar' }],
    ADMINISTRADOR: [
      { label: 'Gestionar trámites', to: '/admin/mantenimiento?subsistema=kipu', icono: 'pi-cog' },
    ],
  },
  kancha: {
    SOLICITANTE: [
      { label: 'Reservar un espacio', to: '/kancha/espacios', icono: 'pi-calendar' },
      { label: 'Reportar una incidencia', to: '/kancha/incidencias', icono: 'pi-camera' },
    ],
    TECNICO: [{ label: 'Atender incidencias', to: '/kancha/bandeja', icono: 'pi-wrench' }],
    SUPERVISOR: [{ label: 'Supervisar espacios e incidencias', to: '/kancha/bandeja', icono: 'pi-chart-bar' }],
    ADMINISTRADOR: [{ label: 'Gestionar Kancha', to: '/admin/mantenimiento?subsistema=kancha', icono: 'pi-cog' }],
  },
}

const DISPONIBLE = { hub: true, katu: true, kipu: true, kancha: true }

const nombreCorto = (app) => (app.key === 'hub' ? 'SaYana' : app.nombre.replace('SaYana ', ''))

export default function AccionesRapidas() {
  const { rol } = usePermisos()

  return (
    <section aria-label="Acciones rápidas">
      <h2 className="hub-titulo-seccion">Acciones rápidas</h2>
      <div className="acciones-grid">
        {APPS.map((app) => {
          const acciones = ACCIONES[app.key]?.[rol] || ACCIONES[app.key]?.SOLICITANTE || []
          return (
            <article className="accion-grupo" key={app.key} style={{ '--eco-color': app.color }}>
              <FrameBorder overlay color={app.color} grosor={13} />
              <header className="accion-cabecera">
                <img src={app.logo} alt="" aria-hidden="true" />
                <div>
                  <span className="accion-nombre-linea">
                    <strong>{nombreCorto(app)}</strong>
                    {!DISPONIBLE[app.key] && <span className="accion-chip">Próximamente</span>}
                  </span>
                  <span>{app.descripcion}</span>
                </div>
              </header>
              <div className="accion-botones">
                {acciones.map((accion) => (
                  <Link key={accion.label} to={accion.to} className="accion-boton">
                    <i className={`pi ${accion.icono}`} aria-hidden="true" />
                    <span className="accion-boton-texto">{accion.label}</span>
                  </Link>
                ))}
              </div>
            </article>
          )
        })}
      </div>
    </section>
  )
}
