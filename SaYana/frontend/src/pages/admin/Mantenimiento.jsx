import { useSearchParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { APPS } from '../../lib/modules.js'
import { usePermisos } from '../../lib/permisos.js'
import KatuMantenimiento from '../../components/katu/KatuMantenimiento.jsx'
import KipuMantenimiento from '../../components/kipu/KipuMantenimiento.jsx'
import KanchaMantenimiento from './kancha/KanchaMantenimiento.jsx'

const SUBSISTEMAS = APPS.filter((app) => app.key !== 'hub')
const IMPLEMENTADO = { katu: true, kipu: true, kancha: true }

export default function Mantenimiento() {
  const [params, setParams] = useSearchParams()
  const { puedeMantenerKatu, puedeMantenerKipu, puedeMantenerKancha } = usePermisos()
  const solicitado = params.get('subsistema')
  const activo = SUBSISTEMAS.some((app) => app.key === solicitado) ? solicitado : 'katu'
  const app = SUBSISTEMAS.find((item) => item.key === activo)
  const puedePorApp = { katu: puedeMantenerKatu, kipu: puedeMantenerKipu, kancha: puedeMantenerKancha }
  const disponible = (key) => IMPLEMENTADO[key] && puedePorApp[key]

  const seleccionar = (key) => setParams({ subsistema: key })

  return (
    <div className="sayana-card mantenimiento-page">
      <div className="katu-admin-encabezado">
        <h1 style={{ fontSize: '1.5rem' }}>Mantenimiento</h1>
        <p style={{ color: 'var(--text-color-secondary)' }}>
          Selecciona el subsistema a mantener. Los cambios se aplican a todo el ecosistema.
        </p>
      </div>

      <div className="mant-subsistemas" role="tablist" aria-label="Subsistemas">
        {SUBSISTEMAS.map((item) => (
          <button
            key={item.key}
            type="button"
            role="tab"
            aria-selected={item.key === activo}
            className={`mant-subsistema ${item.key === activo ? 'activo' : ''}`}
            style={{ '--sub-color': item.color }}
            data-testid={`mant-subsistema-${item.key}`}
            onClick={() => seleccionar(item.key)}
          >
            <img src={item.logo} alt="" aria-hidden="true" />
            <span>{item.nombre.replace('SaYana ', '')}</span>
            {!DISPONIBLE_ETIQUETA(item) && <span className="accion-chip">Próximamente</span>}
          </button>
        ))}
      </div>

      {activo === 'katu' && disponible('katu') && (
        <section className="mant-seccion">
          <div className="katu-admin-encabezado">
            <h2 style={{ fontSize: '1.25rem', margin: '0 0 0.25rem' }}>Katu</h2>
            <p style={{ color: 'var(--text-color-secondary)' }}>
              Servicios, packs, categorías y precios por facultad del catálogo.
            </p>
          </div>
          <KatuMantenimiento />
        </section>
      )}

      {activo === 'kipu' && disponible('kipu') && (
        <section className="mant-seccion">
          <div className="katu-admin-encabezado">
            <h2 style={{ fontSize: '1.25rem', margin: '0 0 0.25rem' }}>Kipu</h2>
            <p style={{ color: 'var(--text-color-secondary)' }}>
              Trámites, requisitos y plantillas de la mesa de partes.
            </p>
          </div>
          <KipuMantenimiento />
        </section>
      )}

      {activo === 'kancha' && disponible('kancha') && (
        <section className="mant-seccion">
          <div className="katu-admin-encabezado">
            <h2 style={{ fontSize: '1.25rem', margin: '0 0 0.25rem' }}>Kancha</h2>
            <p style={{ color: 'var(--text-color-secondary)' }}>
              Espacios, tarifas y categorías de incidencia del campus.
            </p>
          </div>
          <KanchaMantenimiento />
        </section>
      )}

      {!disponible(activo) && (
        <section className="mant-proximamente" style={{ '--sub-color': app.color }}>
          <img src={app.logoCompleto || app.logo} alt="" aria-hidden="true" />
          <strong>{app.nombre}</strong>
          <p>
            {IMPLEMENTADO[activo]
              ? 'Necesitas un rol de administración o supervisión en la facultad para mantener este subsistema.'
              : `El mantenimiento de ${app.nombre.replace('SaYana ', '')} llegará con el módulo.`}
          </p>
          <Button label="Volver a Katu" outlined icon="pi pi-arrow-left" onClick={() => seleccionar('katu')} />
        </section>
      )}
    </div>
  )
}

const DISPONIBLE_ETIQUETA = (item) => IMPLEMENTADO[item.key]
